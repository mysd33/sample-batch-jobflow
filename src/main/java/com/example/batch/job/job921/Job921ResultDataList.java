package com.example.batch.job.job921;


import java.util.List;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

@Value
@Builder
@Jacksonized
public class Job921ResultDataList {

    // 処理結果のリスト
    List<Job921ResultData> list;
}
