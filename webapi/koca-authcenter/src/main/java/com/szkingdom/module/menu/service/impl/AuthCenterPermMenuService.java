package com.szkingdom.module.menu.service.impl;

import com.szkingdom.koca.admin.parameter.model.SysMenu;
import com.szkingdom.koca.admin.parameter.util.tree.TreeUtils;
import com.szkingdom.koca.admin.parameter.vo.response.SysMenuResultVo;
import com.szkingdom.koca.admin.permission.service.impl.PermMenuServiceImpl;
import com.szkingdom.koca.admin.permission.vo.response.UserMenuResultVo;
import com.szkingdom.koca.admin.user.constant.UserConstant;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 登录菜单与系统菜单管理共用组树和排序逻辑，权限过滤仍由 KOCA 处理。 */
@Service("permMenuService")
public class AuthCenterPermMenuService extends PermMenuServiceImpl {

    @Override
    public List<UserMenuResultVo> queryMenuByAuth(
            List<String> menuIds,
            String terminalType,
            String isLoginMenuQuery) {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        if (principal != null
                && !UserConstant.USER_STATUS_NORMAL.equals(principal.getUserStatus())) {
            return new ArrayList<>();
        }
        return super.queryMenuByAuth(menuIds, terminalType, isLoginMenuQuery);
    }

    @Override
    public List<UserMenuResultVo> generateSysMenuResultVo(List<SysMenu> sysMenuList) {
        // 管理端的结果对象不含 terminalType，保留原始记录用于构造登录菜单。
        Map<String, SysMenu> menusById = new HashMap<>();
        for (SysMenu menu : sysMenuList) {
            menusById.put(menu.getMenuId(), menu);
        }

        // covert 会移除入参中的节点，使用副本避免修改查询结果。
        List<SysMenuResultVo> tree = TreeUtils.covert(new ArrayList<>(sysMenuList), SysMenuResultVo.class);
        List<UserMenuResultVo> menus = toUserMenus(tree, menusById);
        delClosedMenu(menus);
        return menus;
    }

    private List<UserMenuResultVo> toUserMenus(List<SysMenuResultVo> nodes, Map<String, SysMenu> menusById) {
        // 后续禁用和权限过滤会原地删除节点，各层都需要可修改的列表。
        List<UserMenuResultVo> menus = new ArrayList<>(nodes.size());
        for (SysMenuResultVo node : nodes) {
            UserMenuResultVo menu = new UserMenuResultVo(menusById.get(node.getMenuId()));
            if (node.getChildren() != null) {
                menu.setChildren(toUserMenus(node.getChildren(), menusById));
            }
            menus.add(menu);
        }
        return menus;
    }
}
