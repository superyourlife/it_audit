/*
 * <p>文件名称: KocaConstants.java</p>
 * <p>项目描述: KOCA 金证云原生平台 v1.3.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */

package com.szkingdom.koca.config;

/**
 * Koca constants.
 *
 * @author Pengcheng Qiu
 * @since 1.0.0, 2019/09/26
 * @version 1.0.0
 */
public final class KocaConstants {

    /**
     * Spring profiles for development, test and production.
     */
    public static final String SPRING_PROFILE_DEVELOPMENT = "dev";

    /**
     * Spring profiles for development, test and production.
     */
    public static final String SPRING_PROFILE_TEST = "test";

    /**
     * Spring profiles for development, test and production.
     */
    public static final String SPRING_PROFILE_PRODUCTION = "prod";

    /**
     * Spring profile used when deploying with Spring Cloud (used when deploying to CloudFoundry).
     */
    public static final String SPRING_PROFILE_CLOUD = "cloud";

    /**
     * Spring profile used when deploying to Heroku.
     */
    public static final String SPRING_PROFILE_HEROKU = "heroku";

    /**
     * Spring profile used when deploying to Amazon ECS.
     */
    public static final String SPRING_PROFILE_AWS_ECS = "aws-ecs";

    /**
     * Spring profile used to enable swagger.
     */
    public static final String SPRING_PROFILE_SWAGGER = "swagger";

    /**
     * Spring profile used to disable running liquibase.
     */
    public static final String SPRING_PROFILE_NO_LIQUIBASE = "no-liquibase";

    /**
     * Spring profile used when deploying to Kubernetes and OpenShift.
     */
    public static final String SPRING_PROFILE_K8S = "k8s";

    private KocaConstants() {
    }
}
