package com.szkingdom.module.warnNotice.service.impl;

import com.szkingdom.koca.admin.file.service.FileInfoService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.warnNotice.dao.WarnNoticeDao;
import com.szkingdom.module.warnNotice.dto.WarnNoticeAttachmentDto;
import com.szkingdom.module.warnNotice.model.WarnNoticeAttachment;
import com.szkingdom.module.warnNotice.util.WarnNoticeContext;
import com.szkingdom.module.warnNotice.vo.WarnNoticeAttachmentVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 附件关联。再次下发、转发、复制和定时生成的通报共用同一个文件，
 * 所以删除附件记录后，只有没有其他记录引用的文件才真正删除，并且等事务提交后再删。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WarnNoticeFiles {

    public static final String NOTICE = "NOTICE";
    public static final String FEEDBACK = "FEEDBACK";
    public static final String SCHEDULE = "SCHEDULE";

    private final WarnNoticeDao dao;
    private final IdGenerator idGenerator;
    private final FileInfoService fileInfoService;
    private final PlatformTransactionManager transactionManager;

    /** 把附件记录改成传入的清单。keepFiles 为 true 时不删除被替换掉的文件（反馈历史还要看）。 */
    public void save(String bizId, String bizType, List<WarnNoticeAttachmentDto> attachments, LocalDateTime now, boolean keepFiles) {
        Map<String, WarnNoticeAttachmentDto> wanted = new LinkedHashMap<>();
        if (attachments != null) {
            for (WarnNoticeAttachmentDto a : attachments) if (a != null && StringUtils.isNotBlank(a.getFileId())) wanted.putIfAbsent(a.getFileId().trim(), a);
        }
        List<String> removed = new ArrayList<>();
        for (WarnNoticeAttachmentVo old : dao.selectAttachments(bizId, bizType)) {
            if (wanted.remove(old.getFileId()) == null) removed.add(old.getFileId());
        }
        if (!removed.isEmpty()) {
            dao.deleteAttachments(bizId, bizType, removed);
            if (!keepFiles) deleteFiles(removed);
        }
        for (WarnNoticeAttachmentDto dto : wanted.values()) {
            WarnNoticeAttachment a = new WarnNoticeAttachment();
            a.setAttachmentId(idGenerator.getId("TSGZ_WARN_ATTACHMENT"));
            a.setBizId(bizId);
            a.setBizType(bizType);
            a.setFileId(dto.getFileId().trim());
            a.setFileName(StringUtils.trimToNull(dto.getFileName()));
            a.setFileType(StringUtils.trimToNull(dto.getFileType()));
            a.setFileSize(dto.getFileSize());
            a.setFileUrl(StringUtils.trimToNull(dto.getFileUrl()));
            a.setCreatedUserId(WarnNoticeContext.currentUserId());
            a.setCreatedUserName(WarnNoticeContext.currentUserName());
            a.setCreatedAt(now);
            dao.insertAttachment(a);
        }
    }

    /** 引用另一条记录的附件，不复制文件。 */
    public void share(String fromId, String fromType, String toId, String toType, LocalDateTime now) {
        List<WarnNoticeAttachmentDto> list = new ArrayList<>();
        for (WarnNoticeAttachmentVo v : dao.selectAttachments(fromId, fromType)) {
            WarnNoticeAttachmentDto dto = new WarnNoticeAttachmentDto();
            dto.setFileId(v.getFileId());
            dto.setFileName(v.getFileName());
            dto.setFileType(v.getFileType());
            dto.setFileSize(v.getFileSize());
            dto.setFileUrl(v.getFileUrl());
            list.add(dto);
        }
        save(toId, toType, list, now, false);
    }

    /** 删除全部附件记录和不再使用的文件。 */
    public void remove(String bizId, String bizType) {
        save(bizId, bizType, List.of(), null, false);
    }

    /** 调用前要先删掉附件记录。 */
    public void deleteFiles(Collection<String> fileIds) {
        Set<String> unused = new LinkedHashSet<>(fileIds);
        unused.removeIf(StringUtils::isBlank);
        if (unused.isEmpty()) return;
        dao.selectFilesInUse(new ArrayList<>(unused)).forEach(unused::remove);
        if (unused.isEmpty()) return;
        List<String> ids = new ArrayList<>(unused);
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            fileInfoService.batchDelete(ids);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // 原事务已经结束，删除文件信息要另开事务才会提交；失败只会留下无用文件，不影响业务
                TransactionTemplate template = new TransactionTemplate(transactionManager);
                template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
                try {
                    template.executeWithoutResult(status -> fileInfoService.batchDelete(ids));
                } catch (RuntimeException e) {
                    log.error("删除附件文件失败，fileIds={}", ids, e);
                }
            }
        });
    }
}
