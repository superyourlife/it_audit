package com.szkingdom.module.warnNotice.service.impl;

import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.admin.user.service.UserRoleInfoService;
import com.szkingdom.koca.admin.user.vo.request.UserRoleQueryVo;
import com.szkingdom.koca.admin.user.vo.response.UserRoleInfoResultVo;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.util.WarnNoticeContext;
import com.szkingdom.module.warnNotice.vo.WarnNoticeContactVo;
import com.szkingdom.module.warnNotice.vo.WarnNoticeReceiptVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.szkingdom.module.warnNotice.util.WarnNoticeRules.*;

/**
 * 预警通报的身份和权限。
 *
 * <p>监管单位按角色名称识别（科技司、中证技术、证监局），证监局再按账号所属辖区区分；
 * 机构按登录信息里的机构编码识别，不接受前端传入的机构编码。</p>
 */
@Component
public class WarnNoticeAccess {

    /** 核心机构、经营机构的运维人员角色编号。 */
    public static final List<String> OPS_ROLES = List.of("10006", "20260714");

    private final WarnNoticeDao dao;
    private final UserInfoService userInfoService;
    private final UserRoleInfoService userRoleInfoService;
    private final boolean mainSite;

    public WarnNoticeAccess(WarnNoticeDao dao, UserInfoService userInfoService, UserRoleInfoService userRoleInfoService,
                            @Value("${sync.enabled:false}") boolean syncEnabled, @Value("${sync.role:}") String syncRole) {
        this.dao = dao;
        this.userInfoService = userInfoService;
        this.userRoleInfoService = userRoleInfoService;
        this.mainSite = !syncEnabled || "zlw".equalsIgnoreCase(StringUtils.trim(syncRole));
    }

    // ------------------------------------------------------------------ 双网

    /** 本环境是否负责判断完成、归档、提醒和定时：没有开双网同步，或者是证联网。 */
    public boolean mainSite() {
        return mainSite;
    }

    public void requireMainSite(String action) {
        if (!mainSite) throw NoticeForm.error(action + "请在证联网操作");
    }

    // ------------------------------------------------------------------ 监管单位

    /** 当前账号所属的监管单位，机构账号为空。有证监局角色的账号只按证监局处理。 */
    public List<String> units() {
        TrustedPrincipal p = principal();
        String roles = roleNames(p);
        if (roles.contains("证监局")) {
            String region = region(agency(p));
            if (region.isEmpty()) throw NoticeForm.error("当前证监局账号没有维护所属辖区，请联系管理员");
            return List.of(bureauCode(region));
        }
        List<String> units = new ArrayList<>();
        if (roles.contains("科技司")) units.add(KJS);
        if (roles.contains("中证技术")) units.add(ZZJS);
        return units;
    }

    public List<String> requireUnits() {
        List<String> units = units();
        if (units.isEmpty()) throw NoticeForm.error("仅监管端角色可操作");
        return units;
    }

    /** 以哪个单位下发：交易运行风险只能由中证技术下发，其他类型三类单位都可以。 */
    public String issueUnit(String noticeType) {
        List<String> units = requireUnits();
        if (!TRADE_RISK.equals(noticeType)) return units.get(0);
        if (!units.contains(ZZJS)) throw NoticeForm.error("交易运行风险只能由中证技术下发");
        return ZZJS;
    }

    public boolean manages(WarnNotice n) {
        return n.getPublisherUnit() != null && units().contains(n.getPublisherUnit());
    }

    /** 编辑、撤回、归档、再次下发、审核反馈、催办都只限下发单位。 */
    public void requireManage(WarnNotice n) {
        requireUnits();
        if (!manages(n)) throw NoticeForm.error("只有下发单位可以操作此通报");
    }

    /** 监管端查看：证监局只看本单位下发的，科技司、中证技术看全部；草稿只有本单位能看。 */
    public void requireView(WarnNotice n) {
        List<String> units = requireUnits();
        boolean own = units.contains(n.getPublisherUnit());
        if (!own && (isBureau(units.get(0)) || DRAFT.equals(n.getNoticeStatus()))) throw NoticeForm.error("当前账号无权查看此通报");
    }

    /** 有账号的证监局编码，作为下发、抄送对象的可选范围。 */
    public List<String> bureaus() {
        UserRoleQueryVo query = new UserRoleQueryVo();
        query.setRoleName("证监局");
        List<UserRoleInfoResultVo> users = userRoleInfoService.findListVo(query);
        Set<String> codes = new LinkedHashSet<>();
        if (users != null) {
            for (UserRoleInfoResultVo user : users) {
                String region = region(user.getIdIssAgcy());
                if (!region.isEmpty()) codes.add(bureauCode(region));
            }
        }
        return new ArrayList<>(codes);
    }

    // ------------------------------------------------------------------ 接收方

    /** 当前账号以什么单位接收通报、抄送和审核意见：监管账号为单位编码，机构账号为机构编码。 */
    public String receiverCode() {
        List<String> units = units();
        String code = units.isEmpty() ? WarnNoticeContext.trustedOrgCode() : units.get(0);
        if (StringUtils.isBlank(code)) throw NoticeForm.error("当前账号没有所属机构");
        return code;
    }

    /** 当前账号能看到的限定范围。 */
    public List<String> audiences() {
        TrustedPrincipal p = principal();
        List<String> audiences = new ArrayList<>();
        if (p == null || p.getAuthRoles() == null) return audiences;
        for (AuthRole role : p.getAuthRoles()) {
            if (role == null) continue;
            if (OPS_ROLES.contains(role.getRoleNo()) && !audiences.contains(AUDIENCE_OPS)) audiences.add(AUDIENCE_OPS);
            if (StringUtils.contains(role.getRoleName(), TRADE_ROLE_NAME) && !audiences.contains(AUDIENCE_TRADE)) audiences.add(AUDIENCE_TRADE);
        }
        return audiences;
    }

    public void requireReceiver(WarnNoticeReceiptVo receipt) {
        if (receipt == null) throw NoticeForm.error("该通报不存在或已撤回");
        if (!receiverCode().equals(receipt.getOrgCode())) throw NoticeForm.error("当前账号无权查看该通报");
        if (receipt.getAudience() != null && !audiences().contains(receipt.getAudience())) {
            throw NoticeForm.error(AUDIENCE_TRADE.equals(receipt.getAudience()) ? "此通报仅限“交易监测运维”账号处理" : "此通知仅限本机构的运维人员处理");
        }
    }

    // ------------------------------------------------------------------ 账号

    /** 账号绑定的姓名、手机号，没有维护的为空，不拦截。 */
    public WarnNoticeContactVo contact() {
        WarnNoticeContactVo contact = dao.selectContact(WarnNoticeContext.currentUserId());
        if (contact == null) contact = new WarnNoticeContactVo();
        if (StringUtils.isBlank(contact.getName())) contact.setName(WarnNoticeContext.currentUserName());
        contact.setName(StringUtils.left(StringUtils.trimToNull(contact.getName()), 64));
        contact.setPhone(StringUtils.left(StringUtils.trimToNull(contact.getPhone()), 32));
        return contact;
    }

    private TrustedPrincipal principal() {
        try {
            return AuthContextHolder.getPrincipal();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String roleNames(TrustedPrincipal p) {
        if (p == null || p.getAuthRoles() == null) return "";
        List<String> names = new ArrayList<>();
        for (AuthRole role : p.getAuthRoles()) if (role != null && StringUtils.isNotBlank(role.getRoleName())) names.add(role.getRoleName());
        return String.join(",", names);
    }

    private String agency(TrustedPrincipal p) {
        Map<String, Object> detail = userInfoService.userDetail(p.getUserNo());
        return detail == null || detail.get("idIssAgcy") == null ? "" : detail.get("idIssAgcy").toString();
    }
}
