package com.livestream.chataction.repository;
import com.livestream.chataction.entity.ChatReport; import org.springframework.data.jpa.repository.JpaRepository;
public interface ChatReportRepository extends JpaRepository<ChatReport,Integer>{ }
