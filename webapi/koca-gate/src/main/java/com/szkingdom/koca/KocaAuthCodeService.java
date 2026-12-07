/*
 * <p>文件名称: KocaAuthCodeService.java</p>
 * <p>项目描述: KOCA 金证云原生平台 </p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */

package com.szkingdom.koca;

import org.springframework.stereotype.Component;

import com.szkingdom.koca.auth.service.AuthCodeService;

/**
 * ff
 *
 * @author master
 * @since ff 2020/10/13
 */
@Component
public class KocaAuthCodeService implements AuthCodeService {

    @Override
    public String createAuthCode(int length) {
        return "123456";
    }
}
