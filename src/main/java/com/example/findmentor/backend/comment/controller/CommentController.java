
package com.example.findmentor.backend.comment.controller;

import com.example.findmentor.backend.comment.dto.CommentResponse;
import com.example.findmentor.backend.comment.dto.CreateCommentRequest;
import com.example.findmentor.backend.comment.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Comments", description = "Endpoints for creating, retrieving, updating and deleting ad comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @Operation(summary = "Create a comment", description = "Adds a comment to a specific ad.")
    @PostMapping("/api/ads/{adId}/comments")
    public ResponseEntity<CommentResponse> createComment(
            @PathVariable Long adId,
            @Valid @RequestBody CreateCommentRequest request,
            Authentication authentication
    ) {
        CommentResponse response = commentService.createComment(
                adId,
                request,
                authentication
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get ad comments", description = "Returns all comments associated with a specific ad.")
    @GetMapping("/api/ads/{adId}/comments")
    public List<CommentResponse> getCommentsByAdId(@PathVariable Long adId) {
        return commentService.getCommentsByAdId(adId);
    }

    @Operation(summary = "Update a comment", description = "Updates an existing comment. Only its author or an authorized administrator can perform this operation.")
    @PutMapping("/api/comments/{commentId}")
    public CommentResponse updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody CreateCommentRequest request,
            Authentication authentication
    ) {
        return commentService.updateComment(
                commentId,
                request,
                authentication
        );
    }

    @Operation(summary = "Delete a comment", description = "Deletes an existing comment. Only its author or an authorized administrator can perform this operation.")
    @DeleteMapping("/api/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long commentId,
            Authentication authentication
    ) {
        commentService.deleteComment(commentId, authentication);
        return ResponseEntity.noContent().build();
    }
}
