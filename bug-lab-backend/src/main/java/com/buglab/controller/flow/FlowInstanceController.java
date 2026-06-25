package com.buglab.controller.flow;

import com.buglab.common.Result;
import com.buglab.service.FlowInstanceService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/flow-instance")
public class FlowInstanceController {

    @Resource
    private FlowInstanceService flowInstanceService;

    @GetMapping("/published-flows")
    public Result<Map<String, Object>> getPublishedFlows() {
        return flowInstanceService.getPublishedFlows();
    }

    @PostMapping("/start")
    public Result<Void> startFlow(@RequestBody Map<String, Object> params,
                                  @RequestHeader("Authorization") String token) {
        return flowInstanceService.startFlow(params, token);
    }

    @GetMapping("/todo")
    public Result<Map<String, Object>> getTodoList(@RequestParam(defaultValue = "1") Integer pageNum,
                                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                                    @RequestHeader("Authorization") String token) {
        return flowInstanceService.getTodoList(pageNum, pageSize, token);
    }

    @GetMapping("/my-started")
    public Result<Map<String, Object>> getMyStarted(@RequestParam(defaultValue = "1") Integer pageNum,
                                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                                     @RequestHeader("Authorization") String token) {
        return flowInstanceService.getMyStarted(pageNum, pageSize, token);
    }

    @GetMapping("/my-handled")
    public Result<Map<String, Object>> getMyHandled(@RequestParam(defaultValue = "1") Integer pageNum,
                                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                                     @RequestHeader("Authorization") String token) {
        return flowInstanceService.getMyHandled(pageNum, pageSize, token);
    }

    @GetMapping("/{id}/detail")
    public Result<Map<String, Object>> getFlowDetail(@PathVariable Long id) {
        return flowInstanceService.getFlowDetail(id);
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody Map<String, Object> params,
                                @RequestHeader("Authorization") String token) {
        String comment = params.get("comment") != null ? params.get("comment").toString() : null;
        @SuppressWarnings("unchecked")
        Map<String, Object> formData = (Map<String, Object>) params.get("formData");
        return flowInstanceService.approve(id, comment, formData, token);
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody Map<String, String> params,
                               @RequestHeader("Authorization") String token) {
        return flowInstanceService.reject(id, params.get("comment"), token);
    }

    @GetMapping("/{id}/assignable-users")
    public Result<Map<String, Object>> getAssignableUsers(@PathVariable Long id) {
        return flowInstanceService.getAssignableUsers(id);
    }

    @PostMapping("/{id}/distribute")
    public Result<Void> distribute(@PathVariable Long id, @RequestBody Map<String, Object> params,
                                   @RequestHeader("Authorization") String token) {
        return flowInstanceService.distribute(id, params, token);
    }

    @GetMapping("/admin/processing")
    public Result<Map<String, Object>> getAllProcessingFlows(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return flowInstanceService.getAllProcessingFlows(pageNum, pageSize, keyword);
    }

    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteFlowInstance(@PathVariable Long id) {
        return flowInstanceService.deleteFlowInstance(id);
    }
}
