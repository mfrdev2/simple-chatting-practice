package com.practice.simplechat.repository;

import com.practice.simplechat.document.UserDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends ElasticsearchRepository<UserDocument, String> {

    Optional<UserDocument> findByUsername(String username);
}
