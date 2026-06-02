package com.example.attendance.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.util.NoSuchElementException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public RedirectView handleMaxUploadSize(RedirectAttributes attributes) {
        log.warn("文件上传超过大小限制");
        attributes.addFlashAttribute("errorMsg", "文件大小超过10MB限制，请选择较小的文件");
        return new RedirectView("/attendance/import");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public RedirectView handleDataIntegrity(DataIntegrityViolationException e, RedirectAttributes attributes) {
        log.error("数据完整性异常: {}", e.getMostSpecificCause().getMessage());
        attributes.addFlashAttribute("errorMsg", "数据操作失败：数据重复或违反约束，请检查输入");
        return new RedirectView("/dashboard");
    }

    @ExceptionHandler(NoSuchElementException.class)
    public RedirectView handleNotFound(NoSuchElementException e, RedirectAttributes attributes) {
        log.warn("资源未找到: {}", e.getMessage());
        attributes.addFlashAttribute("errorMsg", "请求的资源不存在");
        return new RedirectView("/dashboard");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public RedirectView handleBadArgument(IllegalArgumentException e, RedirectAttributes attributes) {
        log.warn("参数错误: {}", e.getMessage());
        attributes.addFlashAttribute("errorMsg", "请求参数错误：" + e.getMessage());
        return new RedirectView("/dashboard");
    }

    @ExceptionHandler(Exception.class)
    public RedirectView handleGeneral(Exception e, RedirectAttributes attributes) {
        log.error("系统异常", e);
        attributes.addFlashAttribute("errorMsg", "系统错误：" + e.getMessage());
        return new RedirectView("/dashboard");
    }
}
