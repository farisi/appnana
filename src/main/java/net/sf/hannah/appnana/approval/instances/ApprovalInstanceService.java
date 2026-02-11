package net.sf.hannah.appnana.approval.instances;

import java.util.Optional;

import org.springframework.stereotype.Service;

import net.sf.hannah.appnana.model.ApprovalInstance;

@Service
public class ApprovalInstanceService {

    private net.sf.hannah.appnana.approval.instances.ApprovalInstanceRepository appIntanRepo;

    public ApprovalInstanceService(ApprovalInstanceRepository appIntanRepo) {
        this.appIntanRepo = appIntanRepo;
    }

    public Optional<ApprovalInstance> findById(Long id) {
        return appIntanRepo.findById(id);
    }

    public ApprovalInstance getDetailForUser(Long a, Long b) {
        return null;
    }

    public ApprovalInstance findByEntityId(Long id) {
        return appIntanRepo.findByEntityId(id);
    }
}
