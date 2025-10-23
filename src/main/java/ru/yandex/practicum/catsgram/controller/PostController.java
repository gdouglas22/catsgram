package ru.yandex.practicum.catsgram.controller;

import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.catsgram.model.Post;
import ru.yandex.practicum.catsgram.service.PostService;

import java.util.Collection;

@RestController
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * GET /posts?from=10&size=5&sort=asc
     * Дефолт: from=0, size=10, sort=desc (10 самых свежих).
     */
    @GetMapping
    public Collection<Post> findAll(
            @RequestParam(name = "from", required = false, defaultValue = "0") Integer from,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(name = "sort", required = false, defaultValue = "desc") String sort
    ) {
        // Нормализуем значение sort: только asc или desc. Любое другое — трактуем как desc.
        String normalizedSort = "asc".equalsIgnoreCase(sort) ? "asc" : "desc";
        return postService.findAll(from, size, normalizedSort);
    }

    @GetMapping("/{id}")
    public Post findById(@PathVariable Long id) {
        return postService.findById(id);
    }

    @GetMapping("/search")
    public Collection<Post> searchPosts(@RequestParam String author) {
        System.out.println("Ищем посты пользователя с именем " + author);
        return null;
    }

    @PostMapping
    public Post create(@RequestBody Post post) {
        return postService.create(post);
    }

    @PutMapping
    public Post update(@RequestBody Post newPost) {
        return postService.update(newPost);
    }
}
