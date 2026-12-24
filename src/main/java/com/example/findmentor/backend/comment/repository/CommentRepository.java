
package com.example.findmentor.backend.comment.repository;

import com.example.findmentor.backend.comment.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByAdId(Long adId);

}
