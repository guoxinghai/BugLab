package com.buglab.controller.bug;

import com.buglab.common.Result;
import com.buglab.entity.BugInfo;
import com.buglab.service.BugService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bug")
public class BugController {

    @Resource
    private BugService bugService;

    @GetMapping("/list")
    public Result<Map<String, Object>> listBugs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String bugName,
            @RequestParam(required = false) String bugType) {
        return bugService.listBugs(pageNum, pageSize, bugName, bugType);
    }

    @PostMapping("/add")
    public Result<Void> addBug(@RequestBody BugInfo bugInfo) {
        return bugService.addBug(bugInfo);
    }

    @PutMapping("/update/{id}")
    public Result<Void> updateBug(@PathVariable Long id, @RequestBody BugInfo bugInfo) {
        return bugService.updateBug(id, bugInfo);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteBug(@PathVariable Long id) {
        return bugService.deleteBug(id);
    }

    @PutMapping("/toggle/{id}")
    public Result<Void> toggleBug(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        return bugService.toggleBug(id, params.get("status"));
    }

    @PostMapping("/bind")
    public Result<Void> bindBug(@RequestBody Map<String, Object> params) {
        return bugService.bindBug(params);
    }

    @GetMapping("/bindings/{bugId}")
    public Result<List<Map<String, Object>>> getBugBindings(@PathVariable Long bugId) {
        return bugService.getBugBindings(bugId);
    }

    @GetMapping("/enabled")
    public Result<List<BugInfo>> getEnabledBugs(@RequestParam String targetType,
                                                  @RequestParam(required = false) String targetId) {
        return bugService.getEnabledBugs(targetType, targetId);
    }
}
