package net.sf.hannah.appnana.approval;

import java.util.Set;

import net.sf.hannah.appnana.model.ApprovalInstance;
import net.sf.hannah.appnana.model.ApprovalStep;

public interface ApprovalResolver {

    Set<Long> resolve(
            ApprovalStep step,
            ApprovalInstance instance
    );
}
