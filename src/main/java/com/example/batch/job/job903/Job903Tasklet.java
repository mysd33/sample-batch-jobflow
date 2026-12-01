package com.example.batch.job.job903;

import com.example.batch.job.job901.Job901ResultData;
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
import tools.jackson.databind.ObjectMapper;

/// Job903のTasklet<br>
///
/// コマンドライン実行例
///
/// ``````
///
/// java -jar app.jar --spring.profiles.active=production,log_default --spring.batch.job.name=job903 inputData="{\"result\":\"result_job902\"}"
/// ``````
@StepScope
@Component
@Slf4j
@RequiredArgsConstructor
public class Job903Tasklet implements Tasklet {

    private static final ApplicationLogger appLogger = LoggerFactory.getApplicationLogger(log);
    private final SfnTaskResultSender sfnTaskResultSender;
    private final ObjectMapper objectMapper;

    // ジョブパラメータの例
    @Value("#{jobParameters['inputData']}")
    private String inputData;

    // StepFunctionsのタスクトークンはOS環境変数TASK_TOKENから取得
    @Value("${TASK_TOKEN:}")
    private String taskToken;

    @Override
    public RepeatStatus execute(@NonNull StepContribution contribution,
        @NonNull ChunkContext chunkContext) throws Exception {
        appLogger.debug("Job903Tasklet実行[inputData:{}]", inputData);
        // Job901の処理結果取得
        Job901ResultData job901ResultData = objectMapper.readValue(inputData,
            Job901ResultData.class);
        appLogger.debug("Job901から受け取った処理結果[result:{}]", job901ResultData.isResult());

        // 処理結果はダミーの値をセットしている。
        // 実際はJob903Taskletの処理結果をセットする。
        Job903ResultData job903ResultData = Job903ResultData.builder().result("result_job903")
            .build();
        // ジョブフローの後続ジョブへ結果を渡すために、StepFunctionsのタスクの実行成功を送信する
        sfnTaskResultSender.sendTaskSuccess(taskToken, job903ResultData);

        return RepeatStatus.FINISHED;
    }
}
