package com.livestream.groupchat.repository;

import com.livestream.groupchat.entity.GroupChatMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupMembersRepository extends JpaRepository<GroupChatMember, Integer> {
    List<GroupChatMember> findByGroupChatId(int groupChatId);

    List<GroupChatMember> findByUserId(int userId);

    java.util.Optional<GroupChatMember> findByGroupChatIdAndUserId(int groupChatId, int userId);
}
