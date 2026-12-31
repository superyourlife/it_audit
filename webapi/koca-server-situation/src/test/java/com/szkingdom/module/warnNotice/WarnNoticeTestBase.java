package com.szkingdom.module.warnNotice;

import com.szkingdom.koca.admin.file.service.FileInfoService;
import com.szkingdom.koca.admin.user.service.UserInfoService;
import com.szkingdom.koca.admin.user.service.UserRoleInfoService;
import com.szkingdom.koca.admin.user.vo.response.UserRoleInfoResultVo;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.service.impl.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.function.Executable;
import org.mockito.MockedStatic;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * 预警通报 2.0 测试环境：先建 1.0 的表，再执行正式的升级脚本，服务、事务和 SQL 都是真实的，只模拟登录和文件服务。
 * 默认用 H2 的 MySQL 模式；加 -Dwarn.it.mysql=jdbc:mysql://127.0.0.1:3306/库名?user=…&password=… 换成真实 MySQL 8（会清空该库的相关表）。
 */
abstract class WarnNoticeTestBase {

    private static final String MIGRATION = "db/migration/V1_0_5_20261231_140000__warn_notice_2_0_xuyz.sql";

    protected AnnotationConfigApplicationContext context;
    protected JdbcTemplate jdbc;
    protected WarnNoticeDao dao;
    protected WarnNoticeServiceImpl service;
    protected WarnNoticeFlow flow;
    protected WarnNoticeFeedbackFlow feedback;
    protected WarnNoticeScheduler scheduler;
    protected WarnNoticeReminder reminder;
    protected final List<String> deletedFiles = new ArrayList<>();
    private final Map<String, String> agencies = new HashMap<>();
    private MockedStatic<AuthContextHolder> auth;
    private TrustedPrincipal current;

    @EnableTransactionManagement(proxyTargetClass = true)
    static class Config {
    }

    @BeforeEach
    void start() throws Exception {
        auth = mockStatic(AuthContextHolder.class);
        auth.when(AuthContextHolder::getPrincipal).thenAnswer(x -> current);
        open(Map.of());
    }

    @AfterEach
    void stop() {
        if (context != null) context.close();
        auth.close();
    }

    /** 重建库和容器；properties 用来切换双网角色。 */
    protected void open(Map<String, Object> properties) throws Exception {
        DataSource ds = dataSource();
        jdbc = new JdbcTemplate(ds);
        run("warn-notice/baseline.sql");
        run(MIGRATION);
        connect(ds, properties);
    }

    /** 用同一个库换一个环境角色。 */
    protected void connect(DataSource ds, Map<String, Object> properties) throws Exception {
        if (context != null) context.close();
        context = new AnnotationConfigApplicationContext();
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", properties));
        context.registerBean(PropertySourcesPlaceholderConfigurer.class, PropertySourcesPlaceholderConfigurer::new);
        context.registerBean(DataSource.class, () -> ds);
        context.registerBean(PlatformTransactionManager.class, () -> new DataSourceTransactionManager(ds));
        SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
        factory.setDataSource(ds);
        factory.setMapperLocations(new Resource[]{new ClassPathResource("mybatis/WarnNoticeDao.xml")});
        var sessions = factory.getObject();
        context.registerBean(WarnNoticeDao.class, () -> new SqlSessionTemplate(sessions).getMapper(WarnNoticeDao.class));
        AtomicLong ids = new AtomicLong(System.nanoTime());
        IdGenerator generator = mock(IdGenerator.class);
        when(generator.getId(anyString())).thenAnswer(x -> "W" + ids.incrementAndGet());
        context.registerBean(IdGenerator.class, () -> generator);
        FileInfoService fileService = mock(FileInfoService.class);
        doAnswer(x -> deletedFiles.addAll(x.getArgument(0))).when(fileService).batchDelete(anyList());
        context.registerBean(FileInfoService.class, () -> fileService);
        UserInfoService users = mock(UserInfoService.class);
        when(users.userDetail(anyString())).thenAnswer(x -> agencies.containsKey(x.<String>getArgument(0)) ? Map.of("idIssAgcy", agencies.get(x.<String>getArgument(0))) : Map.of());
        context.registerBean(UserInfoService.class, () -> users);
        UserRoleInfoService roles = mock(UserRoleInfoService.class);
        when(roles.findListVo(any())).thenAnswer(x -> bureauUsers("北京", "上海证监局"));
        context.registerBean(UserRoleInfoService.class, () -> roles);
        context.register(Config.class, WarnNoticeAccess.class, WarnNoticeFiles.class, WarnNoticeFlow.class, WarnNoticeFeedbackFlow.class,
            WarnNoticeScheduler.class, WarnNoticeReminder.class, WarnNoticeServiceImpl.class);
        context.refresh();
        dao = context.getBean(WarnNoticeDao.class);
        service = context.getBean(WarnNoticeServiceImpl.class);
        flow = context.getBean(WarnNoticeFlow.class);
        feedback = context.getBean(WarnNoticeFeedbackFlow.class);
        scheduler = context.getBean(WarnNoticeScheduler.class);
        reminder = context.getBean(WarnNoticeReminder.class);
    }

    private static List<UserRoleInfoResultVo> bureauUsers(String... regions) {
        List<UserRoleInfoResultVo> list = new ArrayList<>();
        for (String region : regions) {
            UserRoleInfoResultVo vo = new UserRoleInfoResultVo();
            vo.setIdIssAgcy(region);
            list.add(vo);
        }
        return list;
    }

    private static DataSource dataSource() {
        String mysql = System.getProperty("warn.it.mysql");
        if (mysql == null) return new DriverManagerDataSource("jdbc:h2:mem:w" + System.nanoTime() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        DataSource ds = new DriverManagerDataSource(mysql);
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        for (String table : jdbc.queryForList("select table_name from information_schema.tables where table_schema = database()", String.class)) jdbc.execute("drop table " + table);
        return ds;
    }

    private void run(String path) throws Exception {
        String sql = new String(new ClassPathResource(path).getInputStream().readAllBytes(), StandardCharsets.UTF_8).replaceAll("(?m)^--.*$", "");
        for (String statement : sql.split(";\\s*(\\r?\\n|$)")) if (!statement.isBlank()) jdbc.execute(statement);
    }

    // ------------------------------------------------------------------ 登录

    protected void loginKjs() {
        login("kjs", "科技司张", "科技司", null, null);
    }

    protected void loginZzjs() {
        login("zz", "中证李", "中证技术 admin", null, null);
    }

    protected void loginBureau(String region) {
        login("zjj" + region, region + "监管王", "证监局", region, null);
    }

    protected void loginOrg(String user, String org, String... roles) {
        login(user, user, roles.length == 0 ? "机构填报" : roles[0], null, org);
        for (int i = 1; i < roles.length; i++) current.getAuthRoles().add(role(roles[i]));
    }

    private void login(String user, String name, String role, String agency, String org) {
        TrustedPrincipal p = new TrustedPrincipal();
        p.setUserNo(user);
        p.setUserName(name);
        p.setAuthRoles(new java.util.LinkedHashSet<>(List.of(role(role))));
        if (org != null) p.setOthers(new HashMap<>(Map.of("orgInfo", Map.of("orgCode", org))));
        if (agency != null) agencies.put(user, agency);
        current = p;
    }

    private static AuthRole role(String value) {
        AuthRole role = new AuthRole();
        role.setRoleNo(value);
        role.setRoleName(value);
        return role;
    }

    // ------------------------------------------------------------------ 数据

    protected static WarnNoticeSendDto notice(String type, String... orgs) {
        WarnNoticeSendDto q = new WarnNoticeSendDto();
        q.setTitle("测试通报");
        q.setNoticeType(type);
        q.setContent("<p>正文</p>");
        q.setFeedbackRequired("REQUIRED");
        q.setDeadlineTime(LocalDateTime.now().plusDays(3));
        q.setTargetOrgs(orgs(orgs));
        return q;
    }

    protected static List<WarnNoticeOrgDto> orgs(String... codes) {
        List<WarnNoticeOrgDto> list = new ArrayList<>();
        Arrays.stream(codes).forEach(code -> {
            WarnNoticeOrgDto dto = new WarnNoticeOrgDto();
            dto.setOrgCode(code);
            list.add(dto);
        });
        return list;
    }

    protected static WarnNoticeAttachmentDto file(String id) {
        WarnNoticeAttachmentDto dto = new WarnNoticeAttachmentDto();
        dto.setFileId(id);
        dto.setFileName(id + ".pdf");
        return dto;
    }

    /** 当前登录的接收方对某通报提交反馈。 */
    protected void submit(String noticeId, String conclusion, String... fileIds) {
        WarnNoticeIdDto key = new WarnNoticeIdDto();
        key.setNoticeId(noticeId);
        var receipt = service.institutionDetail(key).getReceipt();
        WarnNoticeFeedbackSubmitDto f = new WarnNoticeFeedbackSubmitDto();
        f.setReceiptId(receipt.getReceiptId());
        f.setRevision(receipt.getCustomRevision());
        f.setDisposeConclusion(conclusion);
        f.setFeedbackContent("已处置");
        for (String id : fileIds) f.getAttachments().add(file(id));
        feedback.submit(f);
    }

    protected String receipt(String noticeId, String org) {
        return dao.selectReceiptIdByOrg(noticeId, org);
    }

    protected String status(String noticeId) {
        return jdbc.queryForObject("select notice_status from TSGZ_WARN_NOTICE where notice_id = ?", String.class, noticeId);
    }

    protected String work(String noticeId, String org) {
        return dao.selectReceipt(receipt(noticeId, org)).getFeedbackStatus();
    }

    protected int count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }

    protected static void fails(String message, Executable action) {
        String actual = assertThrows(BizException.class, action).getMessage();
        assertTrue(actual.contains(message), () -> "应提示“" + message + "”，实际：" + actual);
    }
}
