package net.sf.hannah.appnana.inbox;

import java.time.LocalDateTime;

public record ApprovalInboxItem(
        Long instanceId,
        String entityType,
        Long entityId,
        Integer stepOrder,
        String flowName,
        Long applicantId,
        LocalDateTime createdAt
        ) {

}
