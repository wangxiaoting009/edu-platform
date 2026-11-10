package com.eduplatform.course.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eduplatform.common.core.R;
import com.eduplatform.course.dto.FavoriteVO;
import com.eduplatform.course.service.FavoriteService;
import com.eduplatform.system.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{courseId}")
    public R<Void> add(@PathVariable Long courseId,
                       @AuthenticationPrincipal LoginUser loginUser) {
        favoriteService.add(courseId, loginUser.getUserId());
        return R.ok();
    }

    @DeleteMapping("/{courseId}")
    public R<Void> remove(@PathVariable Long courseId,
                          @AuthenticationPrincipal LoginUser loginUser) {
        favoriteService.remove(courseId, loginUser.getUserId());
        return R.ok();
    }

    @GetMapping("/my")
    public R<Page<FavoriteVO>> myFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size,
            @AuthenticationPrincipal LoginUser loginUser) {
        return R.ok(favoriteService.listMy(page, size, loginUser.getUserId()));
    }
}