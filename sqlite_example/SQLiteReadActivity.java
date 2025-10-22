package com.example.chapter06;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.chapter06.bean.UserInfo;
import com.example.chapter06.database.UserDBHelper;
import com.example.chapter06.util.ToastUtil;

import java.util.List;

@SuppressLint("DefaultLocale")
public class SQLiteReadActivity extends AppCompatActivity implements View.OnClickListener {
    private UserDBHelper mHelper; // Declare an UserDBHelper object 声明一个用户数据库帮助器的对象
    private TextView tv_sqlite; // Declare a text view object 声明一个文本视图对象

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sqlite_read);
        tv_sqlite = findViewById(R.id.tv_sqlite);
        findViewById(R.id.btn_delete).setOnClickListener(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Obtain an instance of the database helper 获得数据库帮助器的实例
        mHelper = UserDBHelper.getInstance(this, 1);
        mHelper.openReadLink(); // Open the read connection of the database helper 打开数据库帮助器的读连接
        readSQLite(); // Read all user records saved in the database 读取数据库中保存的所有用户记录
    }

    @Override
    protected void onStop() {
        super.onStop();
        mHelper.closeLink(); // Close database connection 闭数据库连接
    }

    // 读取数据库中保存的所有用户记录
    private void readSQLite() {
        if (mHelper == null) {
            ToastUtil.show(this, "Database connection is empty 数据库连接为空");
            return;
        }
        // Execute database helper query operations
        // 执行数据库帮助器的查询操作
        List<UserInfo> userList = mHelper.query("1=1");//参数 "1=1" 是一个恒真条件，相当于查询所有记录
        String desc = String.format("数据库查询到%d条记录，详情如下：", userList.size());
        for (int i = 0; i < userList.size(); i++) {
            UserInfo info = userList.get(i);
            desc = String.format("%s\n第%d条记录信息如下：", desc, i + 1);
            desc = String.format("%s\n　name：%s", desc, info.name);
            desc = String.format("%s\n　Age:%d", desc, info.age);
            desc = String.format("%s\n　Height：%d", desc, info.height);
            desc = String.format("%s\n　Weight：%f", desc, info.weight);
            desc = String.format("%s\n　Married：%b", desc, info.married);
            desc = String.format("%s\n　Update time：%s", desc, info.update_time);
        }
        if (userList.size() <= 0) {
            desc = "The records retrieved from the database are empty 数据库查询到的记录为空";
        }
        tv_sqlite.setText(desc);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_delete) {
            mHelper.closeLink(); // Close database connection关闭数据库连接
            // Open the write connection of the database helper 打开数据库帮助器的写连接
            mHelper.openWriteLink();
            mHelper.deleteAll(); // Delete all records 删除所有记录
            mHelper.closeLink(); // Close database connection关闭数据库连接
            mHelper.openReadLink(); // Open the read connection of the database helper 打开数据库帮助器的读连接
            readSQLite(); // Read all user records saved in the database 读取数据库中保存的所有用户记录
            ToastUtil.show(this, "All records have been deleted 已删除所有记录");
        }
    }

}
