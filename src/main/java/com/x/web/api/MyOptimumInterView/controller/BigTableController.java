package com.x.web.api.MyOptimumInterView.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.bind.annotation.*;
import com.x.web.api.MyOptimumInterView.beans.BigTableEntity;
import com.x.web.api.MyOptimumInterView.service.BigTableService;
import com.mycomm.itool.utils.R;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Tag(name="MyOptimumInterView",description = "APIs implementation for My Optimum Interview")
@RestController
@RequestMapping("MyOptimumInterView/doInterview")
public class BigTableController {
    @Autowired
    private BigTableService bigTableService;

    @Autowired
    private ObjectMapper objectMapper;

    @Operation(summary = "Read one million records",description = "give a specified page number and page size , api will return the data in the window")
    @RequestMapping(value = "/ReadRecords",method = {RequestMethod.GET})
    public R readRecords(@RequestParam(value = "page_number",defaultValue = "1")Integer page_number,@RequestParam(value = "page_size",defaultValue = "30")Integer page_size){
        Long total = bigTableService.countTableRecords();
        long total_page = total%page_size == 0? total/page_size:total/page_size+1;
        return R.ok(true).put("datas",bigTableService.getList(page_number,page_size)).put("total_page",total_page).put("total",total);
    }

    @Operation(summary = "Download One million records at once",description = "This API will build all data records in the database tables , and return to user in zip-json format")
    @RequestMapping(value = "/downLoadMillionRecords",method = {RequestMethod.GET})
        public Mono<Void> downloadJsonZip(ServerWebExchange exchange) {

            List<BigTableEntity> dataList = new ArrayList<BigTableEntity>();
            for(int i=1;i<=10;i++){
                List<BigTableEntity> dataList_ = bigTableService.getList(i,100000);
                dataList.addAll(dataList_);
            }
            ServerHttpResponse response = exchange.getResponse();
            response.setStatusCode(HttpStatus.OK);
            response.getHeaders().setContentType(MediaType.APPLICATION_OCTET_STREAM);
            response.getHeaders().setContentDisposition(
                    ContentDisposition.attachment().filename("Optimum_large_data.zip").build()
            );

            return response.writeWith(
                    Flux.just(dataList)
                            .map(list -> {
                                try {
                                    byte[] jsonBytes = objectMapper.writeValueAsBytes(list);
                                    return compressToZip(jsonBytes, "optimum.datas.json");
                                } catch (Exception e) {
                                    throw new RuntimeException(e);
                                }
                            })
                            .map(bytes -> response.bufferFactory().wrap(bytes))
            );
    }

    private byte[] compressToZip(byte[] jsonBytes, String fileNameInsideZip) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zipOut = new ZipOutputStream(baos)) {
            ZipEntry zipEntry = new ZipEntry(fileNameInsideZip);
            zipOut.putNextEntry(zipEntry);
            zipOut.write(jsonBytes);
            zipOut.closeEntry();
            zipOut.finish();
            return baos.toByteArray();
        }
    }

}
