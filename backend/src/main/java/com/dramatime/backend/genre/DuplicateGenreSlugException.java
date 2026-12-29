package com.dramatime.backend.genre;

public class DuplicateGenreSlugException extends RuntimeException {

  public DuplicateGenreSlugException(String slug) {
    super("A genre with this slug already exists: " + slug);
  }
}