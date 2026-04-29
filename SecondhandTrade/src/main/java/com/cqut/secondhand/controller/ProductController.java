package com.cqut.secondhand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cqut.secondhand.dto.ProductPublishDTO;
import com.cqut.secondhand.entity.Category;
import com.cqut.secondhand.entity.Product;
import com.cqut.secondhand.entity.ProductMessage;
import com.cqut.secondhand.service.CategoryService;
import com.cqut.secondhand.service.ProductMessageService;
import com.cqut.secondhand.service.ProductService;
import com.cqut.secondhand.service.UserCollectionService;
import com.cqut.secondhand.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品（帖子）REST：列表、详情、发布编辑、分类、收藏、公开留言等。
 */
@RestController
@RequestMapping("/api/product")
@Tag(name = "商品接口", description = "商品发布、分类、留言、收藏")
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ProductMessageService productMessageService;
    @Autowired
    private UserCollectionService userCollectionService;

    @GetMapping("/categories")
    @Operation(summary = "获取分类列表")
    public ResultVO<List<Category>> categories() {
        return ResultVO.success(categoryService.listAll());
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询帖子列表", description = "type: null全部 1出售 2求购")
    public ResultVO<IPage<Product>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        return ResultVO.success(productService.list(page, type, categoryId, keyword, status));
    }

    @GetMapping("/my/list")
    @Operation(summary = "我的帖子列表")
    public ResultVO<IPage<Product>> myList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Page<Product> page = new Page<>(pageNum, pageSize);
        return ResultVO.success(productService.listByUserId(page, userId, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "商品详情")
    public ResultVO<?> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return productService.getDetail(id, userId);
    }

    @PostMapping("/publish")
    @Operation(summary = "发布商品")
    public ResultVO<?> publish(@Validated @RequestBody ProductPublishDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return productService.publish(userId, dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新商品")
    public ResultVO<?> update(@PathVariable Long id, @Validated @RequestBody ProductPublishDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return productService.update(id, userId, dto);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新帖子状态", description = "0 下架 1 在售/有效 2 已售/已解决，仅发布者可操作")
    public ResultVO<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Integer status = body.get("status") != null ? Integer.valueOf(body.get("status").toString()) : null;
        return productService.updateStatus(id, userId, status);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "下架商品")
    public ResultVO<?> remove(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return productService.remove(id, userId);
    }

    @PostMapping("/message")
    @Operation(summary = "商品留言")
    public ResultVO<?> addMessage(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Long productId = body.get("productId") != null ? Long.valueOf(body.get("productId").toString()) : null;
        String content = body.get("content") != null ? body.get("content").toString() : null;
        Long parentMessageId = body.get("parentMessageId") != null ? Long.valueOf(body.get("parentMessageId").toString()) : null;
        return productMessageService.add(productId, userId, content, parentMessageId);
    }

    @GetMapping("/{id}/messages")
    @Operation(summary = "商品留言列表")
    public ResultVO<List<ProductMessage>> messages(@PathVariable Long id) {
        return ResultVO.success(productMessageService.listByProductId(id));
    }

    @GetMapping("/message/my")
    @Operation(summary = "我收到的留言")
    public ResultVO<?> myMessages(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return ResultVO.success(productMessageService.listForOwner(userId));
    }

    @PostMapping("/message/mark-read")
    @Operation(summary = "将收到的商品留言全部标为已读")
    public ResultVO<?> markProductMessagesRead(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        productMessageService.markAllReadForOwner(userId);
        return ResultVO.success("ok");
    }

    @DeleteMapping("/message/{messageId}")
    @Operation(summary = "删除自己的留言")
    public ResultVO<?> deleteOwnMessage(@PathVariable Long messageId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return productMessageService.deleteOwn(userId, messageId);
    }

    @PostMapping("/message/reply")
    @Operation(summary = "帖主回复留言")
    public ResultVO<?> replyMessage(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        Long messageId = body.get("messageId") != null ? Long.valueOf(body.get("messageId").toString()) : null;
        String content = body.get("content") != null ? body.get("content").toString() : null;
        return productMessageService.reply(userId, messageId, content);
    }

    @PostMapping("/collect")
    @Operation(summary = "收藏商品")
    public ResultVO<?> collect(@RequestParam Long productId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return userCollectionService.add(userId, productId);
    }

    @DeleteMapping("/collect")
    @Operation(summary = "取消收藏")
    public ResultVO<?> uncollect(@RequestParam Long productId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.unauthorized("请先登录");
        return userCollectionService.remove(userId, productId);
    }

    @GetMapping("/collect/check")
    @Operation(summary = "是否已收藏")
    public ResultVO<Boolean> checkCollect(@RequestParam Long productId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResultVO.success(false);
        return ResultVO.success(userCollectionService.isCollected(userId, productId));
    }
}
