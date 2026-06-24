package com.buglab.controller.flow;

import com.buglab.common.Result;
import com.buglab.entity.FlowDefinition;
import com.buglab.service.FlowDefinitionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/flow")
public class FlowDefinitionController {

    @Resource
    private FlowDefinitionService flowDefinitionService;

    @GetMapping("/list")
    public Result<Map<String, Object>> listFlows(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String flowName) {
        return flowDefinitionService.listFlows(pageNum, pageSize, flowName);
    }

    @PostMapping("/add")
    public Result<Void> addFlow(@RequestBody FlowDefinition flowDefinition) {
        return flowDefinitionService.addFlow(flowDefinition);
    }

    @PutMapping("/update/{id}")
    public Result<Void> updateFlow(@PathVariable Long id, @RequestBody FlowDefinition flowDefinition) {
        return flowDefinitionService.updateFlow(id, flowDefinition);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteFlow(@PathVariable Long id) {
        return flowDefinitionService.deleteFlow(id);
    }

    @PutMapping("/publish/{id}")
    public Result<Void> publishFlow(@PathVariable Long id) {
        return flowDefinitionService.publishFlow(id);
    }

    @GetMapping("/{id}/nodes")
    public Result<Map<String, Object>> getFlowNodes(@PathVariable Long id) {
        return flowDefinitionService.getFlowNodes(id);
    }

    @PostMapping("/{id}/nodes")
    public Result<Void> saveFlowNodes(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        return flowDefinitionService.saveFlowNodes(id, params);
    }
}
