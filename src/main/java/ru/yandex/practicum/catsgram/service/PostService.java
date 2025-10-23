package ru.yandex.practicum.catsgram.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.Post;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostService {
    private final Map<Long, Post> posts = new HashMap<>();

    /** Старый метод оставим, если где-то используется. */
    public Collection<Post> findAll() {
        // По умолчанию: 10 самых свежих — реализуем через новый метод.
        return findAll(0, 10, "desc");
    }

    /** Новый метод с пагинацией и сортировкой. */
    public Collection<Post> findAll(int from, int size, String sort) {
        if (size <= 0) {
            throw new ConditionsNotMetException("Параметр size должен быть > 0");
        }
        if (from < 0) {
            throw new ConditionsNotMetException("Параметр from не может быть отрицательным");
        }

        Comparator<Post> byDateAsc = Comparator.comparing(Post::getPostDate, Comparator.nullsLast(Comparator.naturalOrder()));
        Comparator<Post> comparator = "asc".equalsIgnoreCase(sort) ? byDateAsc : byDateAsc.reversed();

        return posts.values().stream()
                .sorted(comparator)
                .skip(from)
                .limit(size)
                .collect(Collectors.toList());
    }

    public Post findById(Long id) {
        Post post = posts.get(id);
        if (post == null) {
            throw new NotFoundException("Post с id = " + id + " не найден");
        }
        return post;
    }

    public Post create(Post post) {
        if (post.getDescription() == null || post.getDescription().isBlank()) {
            throw new ConditionsNotMetException("Описание не может быть пустым");
        }

        post.setId(getNextId());
        post.setPostDate(Instant.now());
        posts.put(post.getId(), post);
        return post;
    }

    public Post update(Post newPost) {
        if (newPost.getId() == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }
        if (posts.containsKey(newPost.getId())) {
            Post oldPost = posts.get(newPost.getId());
            if (newPost.getDescription() == null || newPost.getDescription().isBlank()) {
                throw new ConditionsNotMetException("Описание не может быть пустым");
            }
            oldPost.setDescription(newPost.getDescription());
            return oldPost;
        }
        throw new NotFoundException("Пост с id = " + newPost.getId() + " не найден");
    }

    private long getNextId() {
        long currentMaxId = posts.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }
}
