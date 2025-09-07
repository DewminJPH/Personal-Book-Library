# src/test/resources/features/library.feature
Feature: Manage library
  As a user
  I want to add a book
  So that it appears in my library

  Scenario: Add a new valid book
    Given the library API is running
    When I add a book titled "Clean Code" by "Robert C. Martin" with isbn "9780132350884"
    Then I can find "Clean Code" in the results