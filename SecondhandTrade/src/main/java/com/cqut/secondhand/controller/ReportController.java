package com.cqut.secondhand.controller;

import com.cqut.secondhand.service.ProductReportService;
import com.cqut.secondhand.util.AuthUtil;
import com.cqut.secondhand.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 用户举报接口：提交举报、查看我的举报记录。
 */
@RestController
@RequestMapping("/api/report")
@Tag(name = "举报接口", description = "用户对帖子进行举报")
public class ReportController {

    @Autowired
    private ProductReportService productReportService;

    @PostMapping("")
    @Operation(summary = "提交帖子举报")
    public ResultVO<?> submit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = AuthUtil.getUserId(request);
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Long productId = body.get("productId") != null ? Long.valueOf(body.get("productId").toString()) : null;
        String reason = body.get("reason") == null ? null : body.get("reason").toString();
        String detail = body.get("detail") == null ? null : body.get("detail").toString();
        return productReportService.submit(userId, productId, reason, detail);
    }

    @GetMapping("/my")
    @Operation(summary = "我的举报记录")
    public ResultVO<?> myReports(HttpServletRequest request) {
        Long userId = AuthUtil.getUserId(request);
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return ResultVO.success(productReportService.myReports(userId));
    }
}

