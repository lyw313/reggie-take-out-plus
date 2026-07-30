package com.itheima.reggie.controller;

import com.itheima.reggie.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传和下载
 */
@RestController
@RequestMapping("/common")
@Slf4j
public class CommonController {

    @Value("${reggie.path}")
    private String basePath;

    /**
     * 文件上传
     * @param file
     * @return
     */
    @PostMapping("/upload")
    public R<String> upload(MultipartFile file){
        //file是一个临时文件，需要转存到指定位置，否则本次请求完成后临时文件会删除
        log.info(file.toString());

        //原始文件名
        String originalFilename = file.getOriginalFilename();//abc.jpg
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));

        //使用UUID重新生成文件名，防止文件名称重复造成文件覆盖
        String fileName = UUID.randomUUID().toString() + suffix;//dfsdfdfd.jpg

        //创建一个目录对象
        File dir = new File(basePath);
        //判断当前目录是否存在
        if(!dir.exists()){
            //目录不存在，需要创建
            dir.mkdirs();
        }

        try {
            //将临时文件转存到指定位置
            file.transferTo(new File(basePath + fileName));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return R.success(fileName);
    }

    /**
     * 文件下载
     * @param name
     * @param response
     */
    @GetMapping("/download")
    public void download(String name, HttpServletResponse response){
        if(name == null || name.trim().isEmpty()){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        File file = new File(basePath + name);
        try (ServletOutputStream outputStream = response.getOutputStream()){
            java.io.InputStream is = null;
            if(file.exists() && file.isFile()){
                // determine content type
                String contentType = null;
                try {
                    contentType = java.nio.file.Files.probeContentType(file.toPath());
                } catch (Exception ignored) {}
                if(contentType == null) contentType = "application/octet-stream";
                response.setContentType(contentType);
                is = new FileInputStream(file);
            } else {
                // fallback to bundled default image in classpath
                is = this.getClass().getResourceAsStream("/front/images/noImg.png");
                if(is == null){
                    // no fallback available
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    log.warn("Requested file not found and no fallback available: {}", name);
                    return;
                }
                response.setContentType("image/png");
            }

            byte[] buffer = new byte[8192];
            int len;
            while ((len = is.read(buffer)) != -1){
                outputStream.write(buffer,0,len);
            }
            outputStream.flush();
            is.close();
        } catch (FileNotFoundException fnf){
            log.warn("File not found when downloading: {}", name);
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } catch (IOException e) {
            log.error("Error while sending file {}", name, e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

    }
}
