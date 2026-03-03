package com.example.opensearchfields.movies.controller

import com.example.opensearchfields.movies.model.Movie
import com.example.opensearchfields.movies.model.MovieSummary
import com.example.opensearchfields.movies.service.MoviesService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/movies")
class MoviesController(private val moviesService: MoviesService) {

    @GetMapping("/search")
    fun search(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) genre: String?,
        @RequestParam(required = false) minRating: Float?,
        @RequestParam(required = false) maxYear: Int?
    ): List<Movie> = moviesService.search(q, genre, minRating, maxYear)

    @GetMapping("/quick-search")
    fun quickSearch(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) genre: String?,
        @RequestParam(required = false) minRating: Float?,
        @RequestParam(required = false) maxYear: Int?
    ): List<MovieSummary> = moviesService.quickSearch(q, genre, minRating, maxYear)

    @GetMapping("/genres")
    fun genres(): List<String> = moviesService.getGenres()

    @GetMapping("/{id}")
    fun getById(@PathVariable id: String): Movie = moviesService.getById(id)

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(e: NoSuchElementException): Map<String, String> =
        mapOf("error" to (e.message ?: "Not found"))
}
