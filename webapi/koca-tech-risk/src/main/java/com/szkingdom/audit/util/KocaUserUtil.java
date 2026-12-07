package com.szkingdom.audit.util;

import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;

public class KocaUserUtil {

    //获取当前用户ID
    public static String getUserNo() {
        TrustedPrincipal currentUser = AuthContextHolder.getPrincipal(); //获取当前用户信息
        return currentUser.getUserNo();
    }

}
