package net.sf.hannah.appnana.approval.flow;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.hannah.appnana.model.ApprovalFlow;

@Transactional(readOnly = true)
@Service
public class ApprovalFlowConcreate implements ApprovalFlowService {

    private ApprovalFlowRepository afRepo;

    public ApprovalFlowConcreate(ApprovalFlowRepository afRepo) {
        this.afRepo = afRepo;
    }

    @Override
    public List<ApprovalFlow> all() {
        return afRepo.findAll();
    }

    @Transactional
    @Override
    public ApprovalFlow save(ApprovalFlow item) {
        return afRepo.save(item);
    }

    @Override
    public ApprovalFlow findById(Long id) {
        return afRepo.findById(id)
                .orElseThrow(() -> new RuntimeException(" Tidak ditemukan approval flow dengan id " + id));
    }

}
