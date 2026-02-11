package net.sf.hannah.appnana.approval;

import java.util.Set;

public interface DelegationResolver {

    boolean isDelegate(Long employeeId, Set<Long> allowedApprovers);
}
