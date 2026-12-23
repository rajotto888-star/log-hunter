package com.yourname.archiveapp.core.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.yourname.archiveapp.core.model.ArchiveRecord;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ArchiveDao_Impl implements ArchiveDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ArchiveRecord> __insertionAdapterOfArchiveRecord;

  public ArchiveDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfArchiveRecord = new EntityInsertionAdapter<ArchiveRecord>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `archive_records` (`id`,`timestamp`,`app`,`sender`,`direction`,`type`,`body`,`mediaPath`,`simSlot`,`durationSec`,`urgent`,`sha256`,`syncStatus`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ArchiveRecord entity) {
        if (entity.getId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getId());
        }
        if (entity.getTimestamp() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getTimestamp());
        }
        if (entity.getApp() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getApp());
        }
        if (entity.getSender() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getSender());
        }
        if (entity.getDirection() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getDirection());
        }
        if (entity.getType() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getType());
        }
        if (entity.getBody() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getBody());
        }
        if (entity.getMediaPath() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getMediaPath());
        }
        if (entity.getSimSlot() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getSimSlot());
        }
        if (entity.getDurationSec() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getDurationSec());
        }
        final int _tmp = entity.getUrgent() ? 1 : 0;
        statement.bindLong(11, _tmp);
        if (entity.getSha256() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getSha256());
        }
        if (entity.getSyncStatus() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getSyncStatus());
        }
      }
    };
  }

  @Override
  public Object insertRecord(final ArchiveRecord record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfArchiveRecord.insert(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ArchiveRecord>> getAllRecords() {
    final String _sql = "SELECT * FROM archive_records ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"archive_records"}, new Callable<List<ArchiveRecord>>() {
      @Override
      @NonNull
      public List<ArchiveRecord> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfApp = CursorUtil.getColumnIndexOrThrow(_cursor, "app");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfBody = CursorUtil.getColumnIndexOrThrow(_cursor, "body");
          final int _cursorIndexOfMediaPath = CursorUtil.getColumnIndexOrThrow(_cursor, "mediaPath");
          final int _cursorIndexOfSimSlot = CursorUtil.getColumnIndexOrThrow(_cursor, "simSlot");
          final int _cursorIndexOfDurationSec = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSec");
          final int _cursorIndexOfUrgent = CursorUtil.getColumnIndexOrThrow(_cursor, "urgent");
          final int _cursorIndexOfSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "sha256");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final List<ArchiveRecord> _result = new ArrayList<ArchiveRecord>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ArchiveRecord _item;
            final String _tmpId;
            if (_cursor.isNull(_cursorIndexOfId)) {
              _tmpId = null;
            } else {
              _tmpId = _cursor.getString(_cursorIndexOfId);
            }
            final String _tmpTimestamp;
            if (_cursor.isNull(_cursorIndexOfTimestamp)) {
              _tmpTimestamp = null;
            } else {
              _tmpTimestamp = _cursor.getString(_cursorIndexOfTimestamp);
            }
            final String _tmpApp;
            if (_cursor.isNull(_cursorIndexOfApp)) {
              _tmpApp = null;
            } else {
              _tmpApp = _cursor.getString(_cursorIndexOfApp);
            }
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpDirection;
            if (_cursor.isNull(_cursorIndexOfDirection)) {
              _tmpDirection = null;
            } else {
              _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            }
            final String _tmpType;
            if (_cursor.isNull(_cursorIndexOfType)) {
              _tmpType = null;
            } else {
              _tmpType = _cursor.getString(_cursorIndexOfType);
            }
            final String _tmpBody;
            if (_cursor.isNull(_cursorIndexOfBody)) {
              _tmpBody = null;
            } else {
              _tmpBody = _cursor.getString(_cursorIndexOfBody);
            }
            final String _tmpMediaPath;
            if (_cursor.isNull(_cursorIndexOfMediaPath)) {
              _tmpMediaPath = null;
            } else {
              _tmpMediaPath = _cursor.getString(_cursorIndexOfMediaPath);
            }
            final Integer _tmpSimSlot;
            if (_cursor.isNull(_cursorIndexOfSimSlot)) {
              _tmpSimSlot = null;
            } else {
              _tmpSimSlot = _cursor.getInt(_cursorIndexOfSimSlot);
            }
            final Integer _tmpDurationSec;
            if (_cursor.isNull(_cursorIndexOfDurationSec)) {
              _tmpDurationSec = null;
            } else {
              _tmpDurationSec = _cursor.getInt(_cursorIndexOfDurationSec);
            }
            final boolean _tmpUrgent;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfUrgent);
            _tmpUrgent = _tmp != 0;
            final String _tmpSha256;
            if (_cursor.isNull(_cursorIndexOfSha256)) {
              _tmpSha256 = null;
            } else {
              _tmpSha256 = _cursor.getString(_cursorIndexOfSha256);
            }
            final String _tmpSyncStatus;
            if (_cursor.isNull(_cursorIndexOfSyncStatus)) {
              _tmpSyncStatus = null;
            } else {
              _tmpSyncStatus = _cursor.getString(_cursorIndexOfSyncStatus);
            }
            _item = new ArchiveRecord(_tmpId,_tmpTimestamp,_tmpApp,_tmpSender,_tmpDirection,_tmpType,_tmpBody,_tmpMediaPath,_tmpSimSlot,_tmpDurationSec,_tmpUrgent,_tmpSha256,_tmpSyncStatus);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getPendingSyncRecords(final Continuation<? super List<ArchiveRecord>> $completion) {
    final String _sql = "SELECT * FROM archive_records WHERE syncStatus = 'pending'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ArchiveRecord>>() {
      @Override
      @NonNull
      public List<ArchiveRecord> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfApp = CursorUtil.getColumnIndexOrThrow(_cursor, "app");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfBody = CursorUtil.getColumnIndexOrThrow(_cursor, "body");
          final int _cursorIndexOfMediaPath = CursorUtil.getColumnIndexOrThrow(_cursor, "mediaPath");
          final int _cursorIndexOfSimSlot = CursorUtil.getColumnIndexOrThrow(_cursor, "simSlot");
          final int _cursorIndexOfDurationSec = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSec");
          final int _cursorIndexOfUrgent = CursorUtil.getColumnIndexOrThrow(_cursor, "urgent");
          final int _cursorIndexOfSha256 = CursorUtil.getColumnIndexOrThrow(_cursor, "sha256");
          final int _cursorIndexOfSyncStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "syncStatus");
          final List<ArchiveRecord> _result = new ArrayList<ArchiveRecord>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ArchiveRecord _item;
            final String _tmpId;
            if (_cursor.isNull(_cursorIndexOfId)) {
              _tmpId = null;
            } else {
              _tmpId = _cursor.getString(_cursorIndexOfId);
            }
            final String _tmpTimestamp;
            if (_cursor.isNull(_cursorIndexOfTimestamp)) {
              _tmpTimestamp = null;
            } else {
              _tmpTimestamp = _cursor.getString(_cursorIndexOfTimestamp);
            }
            final String _tmpApp;
            if (_cursor.isNull(_cursorIndexOfApp)) {
              _tmpApp = null;
            } else {
              _tmpApp = _cursor.getString(_cursorIndexOfApp);
            }
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpDirection;
            if (_cursor.isNull(_cursorIndexOfDirection)) {
              _tmpDirection = null;
            } else {
              _tmpDirection = _cursor.getString(_cursorIndexOfDirection);
            }
            final String _tmpType;
            if (_cursor.isNull(_cursorIndexOfType)) {
              _tmpType = null;
            } else {
              _tmpType = _cursor.getString(_cursorIndexOfType);
            }
            final String _tmpBody;
            if (_cursor.isNull(_cursorIndexOfBody)) {
              _tmpBody = null;
            } else {
              _tmpBody = _cursor.getString(_cursorIndexOfBody);
            }
            final String _tmpMediaPath;
            if (_cursor.isNull(_cursorIndexOfMediaPath)) {
              _tmpMediaPath = null;
            } else {
              _tmpMediaPath = _cursor.getString(_cursorIndexOfMediaPath);
            }
            final Integer _tmpSimSlot;
            if (_cursor.isNull(_cursorIndexOfSimSlot)) {
              _tmpSimSlot = null;
            } else {
              _tmpSimSlot = _cursor.getInt(_cursorIndexOfSimSlot);
            }
            final Integer _tmpDurationSec;
            if (_cursor.isNull(_cursorIndexOfDurationSec)) {
              _tmpDurationSec = null;
            } else {
              _tmpDurationSec = _cursor.getInt(_cursorIndexOfDurationSec);
            }
            final boolean _tmpUrgent;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfUrgent);
            _tmpUrgent = _tmp != 0;
            final String _tmpSha256;
            if (_cursor.isNull(_cursorIndexOfSha256)) {
              _tmpSha256 = null;
            } else {
              _tmpSha256 = _cursor.getString(_cursorIndexOfSha256);
            }
            final String _tmpSyncStatus;
            if (_cursor.isNull(_cursorIndexOfSyncStatus)) {
              _tmpSyncStatus = null;
            } else {
              _tmpSyncStatus = _cursor.getString(_cursorIndexOfSyncStatus);
            }
            _item = new ArchiveRecord(_tmpId,_tmpTimestamp,_tmpApp,_tmpSender,_tmpDirection,_tmpType,_tmpBody,_tmpMediaPath,_tmpSimSlot,_tmpDurationSec,_tmpUrgent,_tmpSha256,_tmpSyncStatus);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSyncStatus(final List<String> ids, final String status,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("UPDATE archive_records SET syncStatus = ");
        _stringBuilder.append("?");
        _stringBuilder.append(" WHERE id IN (");
        final int _inputSize = ids.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        if (status == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, status);
        }
        _argIndex = 2;
        for (String _item : ids) {
          if (_item == null) {
            _stmt.bindNull(_argIndex);
          } else {
            _stmt.bindString(_argIndex, _item);
          }
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
