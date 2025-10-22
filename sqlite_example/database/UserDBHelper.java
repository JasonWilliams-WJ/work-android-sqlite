package com.example.chapter06.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.chapter06.bean.UserInfo;

import java.util.ArrayList;
import java.util.List;

@SuppressLint("DefaultLocale")
public class UserDBHelper extends SQLiteOpenHelper {
    private static final String TAG = "UserDBHelper";  // use “static final” to define a global constant
    private static final String DB_NAME = "user.db"; // The name of the database 数据库的名称
    private static final int DB_VERSION = 1; // Version number of the database 数据库的版本号
    private static UserDBHelper mHelper = null; // instance of database helper 数据库帮助器的实例

    //静态变量在内存中只有一个副本。静态变量在使用前不需要创建类的实例。
    // Static variables have only one copy in memory. Static variables do not require creating an instance of a class before use.
    private SQLiteDatabase mDB = null; // instance of databases 数据库的实例
    public static final String TABLE_NAME = "user_info"; // 表的名称

    private UserDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    private UserDBHelper(Context context, int version) {
        super(context, DB_NAME, null, version);
    }

    // Using singleton pattern to obtain the unique instance of database helper
    // 利用单例模式获取数据库帮助器的唯一实例
    public static UserDBHelper getInstance(Context context, int version) {
        if (version > 0 && mHelper == null) {
            mHelper = new UserDBHelper(context, version);
        } else if (mHelper == null) {
            mHelper = new UserDBHelper(context);
        }
        return mHelper;
    }
    // Open a read connection to the database
    // 打开数据库的读连接
    public SQLiteDatabase openReadLink() {
        if (mDB == null || !mDB.isOpen()) {
            mDB = mHelper.getReadableDatabase();
        }
        return mDB;
    }

    // Open a write connection to the database
    // 打开数据库的写连接
    public SQLiteDatabase openWriteLink() {
        if (mDB == null || !mDB.isOpen()) {
            mDB = mHelper.getWritableDatabase();
        }
        return mDB;
    }

    // Open a write connection to the database
    // 关闭数据库连接
    public void closeLink() {
        if (mDB != null && mDB.isOpen()) {
            mDB.close();
            mDB = null;
        }
    }

    // Create a database and execute table building statements 创建数据库，执行建表语句
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate");
        String drop_sql = "DROP TABLE IF EXISTS " + TABLE_NAME + ";";
        Log.d(TAG, "drop_sql:" + drop_sql);
        db.execSQL(drop_sql);
        String create_sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                + "_id INTEGER PRIMARY KEY  AUTOINCREMENT NOT NULL,"
                + "name VARCHAR NOT NULL," + "age INTEGER NOT NULL,"
                + "height INTEGER NOT NULL," + "weight FLOAT NOT NULL,"
                + "married INTEGER NOT NULL," + "update_time VARCHAR NOT NULL"
                //When demonstrating a database upgrade, first annotate the following line
                // 演示数据库升级时要先把下面这行注释
                + ",phone VARCHAR" + ",password VARCHAR"
                + ");";
        Log.d(TAG, "create_sql:" + create_sql);
        db.execSQL(create_sql); // Execute complete SQL statements 执行完整的SQL语句
    }

    // Upgrade the database and execute table structure change statements
    // 升级数据库，执行表结构变更语句
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "onUpgrade oldVersion=" + oldVersion + ", newVersion=" + newVersion);
        if (newVersion > 1) {
            //The ALTER command in Android does not support adding multiple columns at once and can only be added multiple times
            // Android的ALTER命令不支持一次添加多列，只能分多次添加
            String alter_sql = "ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + "phone VARCHAR;";
            Log.d(TAG, "alter_sql:" + alter_sql);
            db.execSQL(alter_sql);
            alter_sql = "ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + "password VARCHAR;";
            Log.d(TAG, "alter_sql:" + alter_sql);
            db.execSQL(alter_sql); // Execute complete SQL statements 执行完整的SQL语句
        }
    }

    // Delete table records based on specified conditions
    // 根据指定条件删除表记录
    public int delete(String condition) {
        // Execute the delete record action, which returns the number of deleted records
        // 执行删除记录动作，该语句返回删除记录的数目
        return mDB.delete(TABLE_NAME, condition, null);
    }

    // 删除该表的所有记录
    public int deleteAll() {
        // Execute the delete record action, which returns the number of deleted records
        // 执行删除记录动作，该语句返回删除记录的数目
        return mDB.delete(TABLE_NAME, "1=1", null);
    }

    // Add a record to this table 往该表添加一条记录
    public long insert(UserInfo info) {
        List<UserInfo> infoList = new ArrayList<UserInfo>();
        infoList.add(info);
        return insert(infoList);
    }

    // Add multiple records to this table 往该表添加多条记录
    public long insert(List<UserInfo> infoList) {
        long result = -1;
        for (int i = 0; i < infoList.size(); i++) {
            UserInfo info = infoList.get(i);
            List<UserInfo> tempList = new ArrayList<UserInfo>();
            // If there is a record with the same name, update the record
            // 如果存在同名记录，则更新记录
            // Please note that the equal sign in the conditional statement should be enclosed in single quotation marks
            // 注意条件语句的等号后面要用单引号括起来
            if (info.name != null && info.name.length() > 0) {
                String condition = String.format("name='%s'", info.name);
                tempList = query(condition);
                if (tempList.size() > 0) {
                    update(info, condition);
                    result = tempList.get(0).rowid;
                    continue;
                }
            }
            // If the same phone number exists, update the record
            // 如果存在同样的手机号码，则更新记录
            if (info.phone != null && info.phone.length() > 0) {
                String condition = String.format("phone='%s'", info.phone);
                tempList = query(condition);
                if (tempList.size() > 0) {
                    update(info, condition);
                    result = tempList.get(0).rowid;
                    continue;
                }
            }
            // If there are no unique duplicate records, insert a new record
            // 不存在唯一性重复的记录，则插入新记录
            // ContentValues主要用于在Android中封装键值对数据，常用于ContentProvider操作和数据库事务的参数传递。
            ContentValues cv = new ContentValues();
            cv.put("name", info.name);
            cv.put("age", info.age);
            cv.put("height", info.height);
            cv.put("weight", info.weight);
            cv.put("married", info.married);
            cv.put("update_time", info.update_time);
            cv.put("phone", info.phone);
            cv.put("password", info.password);
            // Execute the insert record action, which returns the line number of the inserted record
            // 执行插入记录动作，该语句返回插入记录的行号
            result = mDB.insert(TABLE_NAME, "", cv);
            if (result == -1) { // If the addition is successful, return the line number; if the addition fails, return -1 添加成功则返回行号，添加失败则返回-1
                return result;
            }
        }
        return result;
    }

    // Update specified table records based on conditions 根据条件更新指定的表记录
    public int update(UserInfo info, String condition) {
        //ContentValues主要用于在Android中封装键值对数据，常用于ContentProvider操作和数据库事务的参数传递。
        ContentValues cv = new ContentValues();
        cv.put("name", info.name);
        cv.put("age", info.age);
        cv.put("height", info.height);
        cv.put("weight", info.weight);
        cv.put("married", info.married);
        cv.put("update_time", info.update_time);
        cv.put("phone", info.phone);
        cv.put("password", info.password);
        // Execute the update record action, which returns the number of updated records
        // 执行更新记录动作，该语句返回更新的记录数量
        return mDB.update(TABLE_NAME, cv, condition, null);
    }

    public int update(UserInfo info) {
        // Execute the update record action, which returns the number of updated records
        // 执行更新记录动作，该语句返回更新的记录数量
        return update(info, "rowid=" + info.rowid);
    }

    // Query records based on specified conditions and return a list of result data
    // 根据指定条件查询记录，并返回结果数据列表
    public List<UserInfo> query(String condition) {
        String sql = String.format("select rowid,_id,name,age,height," +
                        "weight,married,update_time,phone,password " +
                        "from %s where %s;", TABLE_NAME, condition);
        Log.d(TAG, "query sql: " + sql);
        List<UserInfo> infoList = new ArrayList<UserInfo>();
        // Execute record query action, this statement returns the cursor of the result set
        // 执行记录查询动作，该语句返回结果集的游标
        Cursor cursor = mDB.rawQuery(sql, null);
        // Loop to retrieve each record pointed to by the cursor
        // 循环取出游标指向的每条记录
        while (cursor.moveToNext()) {
            UserInfo info = new UserInfo();
            info.rowid = cursor.getLong(0); // Retrieve long integer numbers 取出长整型数
            info.xuhao = cursor.getInt(1); // Extract integer numbers
            info.name = cursor.getString(2); // Extract string
            info.age = cursor.getInt(3); // Extract integer numbers 取出整型数
            info.height = cursor.getLong(4); // Retrieve long integer numbers 取出长整型数
            info.weight = cursor.getFloat(5); // Extract floating point number 取出浮点数
            //SQLite does not have a boolean type. Use 0 to represent false and 1 to represent true
            // SQLite没有布尔型，用0表示false，用1表示true
            info.married = (cursor.getInt(6) == 0) ? false : true;
            info.update_time = cursor.getString(7); // 取出字符串
            info.phone = cursor.getString(8); // 取出字符串
            info.password = cursor.getString(9); // 取出字符串
            infoList.add(info);
        }
        cursor.close(); // Query completed, close database cursor 查询完毕，关闭数据库游标
        return infoList;
    }

    // Query specified records based on mobile phone number
    // 根据手机号码查询指定记录
    public UserInfo queryByPhone(String phone) {
        UserInfo info = null;
        List<UserInfo> infoList = query(String.format("phone='%s'", phone));
        // There is login information for this phone number
        // 存在该号码的登录信息
        if (infoList.size() > 0) {
            info = infoList.get(0);
        }
        return info;
    }

}
