package com.practice.simplechat.repository;

import com.practice.simplechat.document.MessageDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends ElasticsearchRepository<MessageDocument, String> {

    List<MessageDocument> findBySenderIdAndReceiverIdOrderByTimestampAsc(String senderId, String receiverId);
}
