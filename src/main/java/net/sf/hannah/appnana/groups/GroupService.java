package net.sf.hannah.appnana.groups;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GroupService {

    public GroupDto store(GroupDto group);

    Page<GroupDto> groups(Pageable page);

    List<GroupDto> groups();

    public GroupDto findById(Integer id);

    public void destroy(Integer id);

    public GroupDto addPermission(Integer id, Set<Long> roles);
}
