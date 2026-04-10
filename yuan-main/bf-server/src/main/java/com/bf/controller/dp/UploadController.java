package com.bf.controller.dp;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.bf.result.Dp_Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("upload")
public class UploadController {

    @Value("${hmdp.image-upload-dir}")
    private String imageUploadDir;

    /**
     * 上传探店博文图片
     * @param image
     * @return
     */
    @PostMapping("blog")
    public Dp_Result uploadImage(@RequestParam("file") MultipartFile image) {
        try {
            String originalFilename = image.getOriginalFilename();
            String fileName = createNewFileName(originalFilename);
            String localPath = fileName.startsWith("/imgs") ? fileName.substring("/imgs".length()) : fileName;
            image.transferTo(new File(imageUploadDir, localPath));
            log.debug("文件上传成功，{}", fileName);
            return Dp_Result.ok(fileName);
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 删除探店博文图片
     * @param filename 图片名称
     * @return 无
     */
    @DeleteMapping("/blog/delete")
    public Dp_Result deleteBlogImg(@RequestParam("name") String filename) {
        File file = new File(imageUploadDir, filename);
        if (file.isDirectory()) {
            return Dp_Result.fail("错误的文件名称");
        }
        FileUtil.del(file);
        return Dp_Result.ok();
    }

    private String createNewFileName(String originalFilename) {
        String suffix = StrUtil.subAfter(originalFilename, ".", true);
        String name = UUID.randomUUID().toString();
        int hash = name.hashCode();
        int d1 = hash & 0xF;
        int d2 = (hash >> 4) & 0xF;
        File dir = new File(imageUploadDir, StrUtil.format("blogs/{}/{}", d1, d2));
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return StrUtil.format("/imgs/blogs/{}/{}/{}.{}", d1, d2, name, suffix);
    }
}
