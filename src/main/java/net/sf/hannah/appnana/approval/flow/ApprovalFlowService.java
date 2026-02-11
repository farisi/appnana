package net.sf.hannah.appnana.approval.flow;

import java.util.List;

import net.sf.hannah.appnana.model.ApprovalFlow;

public interface ApprovalFlowService {

    List<ApprovalFlow> all();

    ApprovalFlow save(ApprovalFlow item);

    ApprovalFlow findById(Long id);
}
