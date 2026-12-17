package com.csu.campusloop.controller;

import com.csu.campusloop.service.RecommendService;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.RecommendItemVO;
import com.csu.campusloop.vo.Result;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

/** 模块 09。游客可以看推荐，收藏必须使用当前会话的身份。 */
@RestController
public class RecommendController {
    private final RecommendService service;

    public RecommendController(RecommendService service) {
        this.service = service;
    }

    @GetMapping("/api/recommendations")
    public Result<List<RecommendItemVO>> list(@RequestParam(value = "campus", required = false) String campus,
            @SessionAttribute(value = LoginUser.SESSION_KEY, required = false) LoginUser current) {
        return Result.ok(service.recommend(campus, current));
    }

    @PostMapping("/api/items/{id}/favorite")
    public Result<Map<String, Boolean>> toggle(@PathVariable("id") Integer id,
            @SessionAttribute(value = LoginUser.SESSION_KEY, required = false) LoginUser current) {
        return Result.ok(Map.of("favorited", service.toggleFavorite(id, current)));
    }
}
