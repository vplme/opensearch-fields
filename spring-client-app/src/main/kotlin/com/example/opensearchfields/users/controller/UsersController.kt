package com.example.opensearchfields.users.controller

import com.example.opensearchfields.users.model.User
import com.example.opensearchfields.users.model.UserSummary
import com.example.opensearchfields.users.service.UsersService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/users")
class UsersController(private val usersService: UsersService) {

    @GetMapping("/search")
    fun search(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) role: String?
    ): List<User> = usersService.search(q, role)

    @GetMapping("/quick-search")
    fun quickSearch(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) role: String?
    ): List<UserSummary> = usersService.quickSearch(q, role)

    @GetMapping("/roles")
    fun roles(): List<String> = usersService.getRoles()

    @GetMapping("/{id}")
    fun getById(@PathVariable id: String): User = usersService.getById(id)

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(e: NoSuchElementException): Map<String, String> =
        mapOf("error" to (e.message ?: "Not found"))
}
