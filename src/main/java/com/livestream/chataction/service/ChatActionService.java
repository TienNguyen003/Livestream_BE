package com.livestream.chataction.service;

import com.livestream.chataction.entity.*; import com.livestream.chataction.repository.*; import com.livestream.common.exception.*; import com.livestream.user.repository.UserRepository;
import lombok.RequiredArgsConstructor; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Service;
import java.time.LocalDateTime; import java.util.Map;

@Service @RequiredArgsConstructor
public class ChatActionService {
    private final ChatBlockRepository blockRepo; private final ChatArchiveRepository archiveRepo; private final ChatReportRepository reportRepo; private final UserRepository userRepository;

    private int me(){ var ctx=SecurityContextHolder.getContext(); if(ctx==null||ctx.getAuthentication()==null) throw new AppException(ErrorCode.UNAUTHENTICATED);
        return userRepository.findByUsername(ctx.getAuthentication().getName()).orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED)).getId(); }

    public void block(long chatId,int chatType){ int userId=me(); ChatBlock b=blockRepo.findByUserIdAndChatIdAndChatType(userId,chatId,chatType).orElse(ChatBlock.builder().userId(userId).chatId(chatId).chatType(chatType).build()); b.setActive(true); blockRepo.save(b);} 
    public void unblock(long chatId,int chatType){ int userId=me(); blockRepo.findByUserIdAndChatIdAndChatType(userId,chatId,chatType).ifPresent(b->{b.setActive(false); blockRepo.save(b);}); }
    public void archive(long chatId,int chatType){ int userId=me(); ChatArchive a=archiveRepo.findByUserIdAndChatIdAndChatType(userId,chatId,chatType).orElse(ChatArchive.builder().userId(userId).chatId(chatId).chatType(chatType).build()); a.setActive(true); archiveRepo.save(a);} 
    public void unarchive(long chatId,int chatType){ int userId=me(); archiveRepo.findByUserIdAndChatIdAndChatType(userId,chatId,chatType).ifPresent(a->{a.setActive(false); archiveRepo.save(a);}); }
    public void report(Map<String,Object> body){ int userId=me(); long chatId=((Number)body.get("chatId")).longValue(); int chatType= body.get("chatType")==null?0:((Number)body.get("chatType")).intValue(); String reason= body.get("reason")!=null?String.valueOf(body.get("reason")):null; reportRepo.save(ChatReport.builder().reporterId(userId).chatId(chatId).chatType(chatType).reason(reason).createdAt(LocalDateTime.now()).build()); }
}
