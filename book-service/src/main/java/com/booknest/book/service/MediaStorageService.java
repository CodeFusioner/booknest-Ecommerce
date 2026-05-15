package com.booknest.book.service;

import org.springframework.web.multipart.MultipartFile;

public interface MediaStorageService {
    String uploadBookCover(MultipartFile file);
}