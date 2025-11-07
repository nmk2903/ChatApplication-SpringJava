package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.PostRequest;
import com.ChatApp.ChatApplicationProject.dto.response.PostResponse;
import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.entity.PostModel.Post;
import com.ChatApp.ChatApplicationProject.exception.AppException;
import com.ChatApp.ChatApplicationProject.exception.ErrorCode;
import com.ChatApp.ChatApplicationProject.mapper.PostMapper;
import com.ChatApp.ChatApplicationProject.repository.PostRepository;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

//Tao interface de cho viec test
//Theo kien truc Dependency Inversion Principle
public interface IPostService {
    PostResponse createPost(PostRequest request);

    List<PostResponse> getPagingPost(int page);

    PostResponse updatePost(String postId, PostRequest request);

    void deletePost(String postId);

    List<PostResponse> searchPosts(String content);
}

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
class PostService implements IPostService {
    PostRepository postRepository;
    UserRepository userRepository;
    PostMapper postMapper;

    @PreAuthorize("hasAuthority('CREATE_POST')")
    public PostResponse createPost(PostRequest request) {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        Post p = Post.builder()
                .content(request.getContent())
                .image(request.getImage())
                .owner(userRepository.findUserById(userId))
                .createdAt(now)
                .updatedAt(now)
                .build();
        postRepository.save(p);
        return postMapper.toPostResponse(p);
    }

    public List<PostResponse> getPagingPost(int page) {
        PageRequest pageRequest = PageRequest.of(page, 5, Sort.by(Sort.Direction.DESC, "createdAt"));
        var posts = postRepository.findAll(pageRequest);
        return posts
                .stream()
                .map(m -> postMapper.toPostResponse(m))
                .toList();
    }


    @PreAuthorize("hasAuthority('CREATE_POST')")
    public PostResponse updatePost(String postId, PostRequest request) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        LocalDateTime now = LocalDateTime.now().withNano(0);

        Post p = postRepository.findById(postId).orElseThrow(() -> new AppException(ErrorCode.POST_KHONG_TON_TAI));

        if (!p.getOwner().getId().equals(userId)) {
            throw new AppException(ErrorCode.USER_KHONG_CO_QUYEN);
        }

        p.setContent(request.getContent());
        p.setImage(request.getImage());
        p.setUpdatedAt(now);
        return postMapper.toPostResponse(postRepository.save(p));
    }

    @PreAuthorize("hasAuthority('CREATE_POST')")
    public void deletePost(String postId) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        Post p = postRepository.findById(postId).orElseThrow(()-> new AppException(ErrorCode.POST_KHONG_TON_TAI));
        if (!p.getOwner().getId().equals(userId)) {
            throw new AppException(ErrorCode.USER_KHONG_CO_QUYEN);
        }
        postRepository.delete(p);
    }

    public List<PostResponse> searchPosts(String content) {
        List<Post> posts = postRepository.findByContentContainingIgnoreCase(content);
        return posts.stream().map(m -> postMapper.toPostResponse(m)).toList();
    }

}
