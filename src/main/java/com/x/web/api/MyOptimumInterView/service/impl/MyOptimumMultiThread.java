package com.x.web.api.MyOptimumInterView.service.impl;

import com.x.web.api.MyOptimumInterView.service.OptimumMultiThread;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Component("optimumMultiThread")
public class MyOptimumMultiThread implements OptimumMultiThread {

    @Autowired
    private Executor bwsAsyncServiceExecutor;
    /**
     * Develop a Java-based multithreaded application to process six tasks (A, B, C,
     * D, E, and F) with the following execution flow:
     * Tasks A &amp; B should run in parallel.
     *  Tasks C &amp; D should run in parallel after A &amp; B complete.
     *  The output of A &amp; B should be fed into C &amp; D.
     *  The output of C &amp; D should be fed into F for final processing.
     *  Design the application to handle success and failure modes for each task to
     * ensure robustness and reliability.
     */

    CompletableFuture<String> taskA =null;
    CompletableFuture<String> taskB =null;
    CompletableFuture<String> taskC =null;
    CompletableFuture<String> taskD =null;
    CompletableFuture<String> taskE =null;
    CompletableFuture<String> taskF =null;

    @Override
    public void doMultiThread() {

        taskA = CompletableFuture.supplyAsync(()->{
            log.info("Task A is running now...");
            return "response from Task A";
        },bwsAsyncServiceExecutor);

        taskB = CompletableFuture.supplyAsync(()->{
            log.info("Task B is running now...");
            return "response from Task B";
        },bwsAsyncServiceExecutor);

        taskA.thenAcceptBothAsync(taskB,(resultA,resultB)->{
            //log.info("TaskA and TaskB are done ....resultA:{},resultB:{}",resultA,resultB);

            taskC = CompletableFuture.supplyAsync(()->{
                log.info("Task C is running now...get the Output from Task A:{}",resultA);
                return "response  from Task C";
            },bwsAsyncServiceExecutor);

             taskD = CompletableFuture.supplyAsync(()->{
                log.info("Task D is running now...get the Output from Task B:{}",resultB);
                return "response from Task D";
            },bwsAsyncServiceExecutor);

            taskC.thenAcceptBothAsync(taskD,(resultC,resultD)->{

                taskE = CompletableFuture.supplyAsync(()->{
                    log.info("Final process in Task E is running now...it can access the output from task C:{}",resultC);
                    return "response from Task E";
                },bwsAsyncServiceExecutor);
                taskF = CompletableFuture.supplyAsync(()->{
                    log.info("Final process in Task F is running now...it can access the output from task D:{}",resultD);
                    return "response from Task F";
                },bwsAsyncServiceExecutor).exceptionally((exp)->{
                    log.info("do the exception handling if any exception in Task E and Task F");
                    return null;
                });


            },bwsAsyncServiceExecutor).exceptionally((exp)->{
                log.info("do the exception handling if any exception in Task C and Task D");
                return null;
            });

        },bwsAsyncServiceExecutor).exceptionally((exp)->{
            log.info("do the exception handling if any exception in Task A and Task B");
            return null;
        });

/**


         *

         */


    }
}
