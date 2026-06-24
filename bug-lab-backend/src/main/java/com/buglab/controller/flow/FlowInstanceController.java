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
    public Result<Void> approve(@PathVariable Long id, @RequestBody Map<String, String> params,
                                @RequestHeader("Authorization") String token) {
        return flowInstanceService.approve(id, params.get("comment"), token);
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody Map<String, String> params,
                               @RequestHeader("Authorization") String token) {
        return flowInstanceService.reject(id, params.get("comment"), token);
    }
}
