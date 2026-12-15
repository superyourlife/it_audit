package com.szkingdom.module.sync.remote;

/** 调用互联网同步接口失败。 */
public class SyncRemoteException extends RuntimeException {

    public SyncRemoteException(String message) {
        super(message);
    }

    public SyncRemoteException(String message, Throwable cause) {
        super(message, cause);
    }
}
