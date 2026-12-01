package com.example.batch.job.job912;

import com.example.fw.batch.jobflow.sfn.SfnTaskResultSender;
import com.example.fw.common.logging.ApplicationLogger;
import com.example.fw.common.logging.LoggerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/// Job912のTasklet
///
/// コマンドライン実行例
///
/// ```
/// java -jar app.jar --spring.profiles.active=production,log_default --spring.batch.job.name=job912 inputData=input912
/// ```
@StepScope
@Component
@Slf4j
@RequiredArgsConstructor
public class Job912Tasklet implements Tasklet {

    private static final ApplicationLogger appLogger = LoggerFactory.getApplicationLogger(log);
    private final SfnTaskResultSender sfnTaskResultSender;

    // ジョブパラメータの例
    @Value("#{jobParameters['inputData']}")
    private String inputData;

    // StepFunctionsのタスクトークンはOS環境変数TASK_TOKENから取得
    @Value("${TASK_TOKEN:}")
    private String taskToken;

    @Override
    public RepeatStatus execute(@NonNull StepContribution contribution,
        @NonNull ChunkContext chunkContext) throws Exception {
        appLogger.debug("Job912Tasklet実行[inputData:{}]", inputData);
        // 処理結果はダミーの値をセットしている。
        // 実際はJob912Taskletの処理結果をセットする。
        Job912ResultData job912ResultData = Job912ResultData.builder().result("result_job912")
            .build();

        // ジョブフローの後続ジョブへ結果を渡すために、StepFunctionsのタスクの実行成功を送信する
        sfnTaskResultSender.sendTaskSuccess(taskToken, job912ResultData);

        return RepeatStatus.FINISHED;
    }
}
