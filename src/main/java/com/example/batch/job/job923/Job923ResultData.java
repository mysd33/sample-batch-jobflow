package com.example.batch.job.job923;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

/// Job923Taskletの処理結果を格納するクラス<br>
///
/// ジョブフローの後続ジョブへ結果を渡すためのクラスの例
@Value
@Builder
@Jacksonized
public class Job923ResultData {

    // 処理結果の例
    String result;
}
