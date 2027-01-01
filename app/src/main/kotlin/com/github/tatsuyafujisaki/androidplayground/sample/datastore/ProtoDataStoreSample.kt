package com.github.tatsuyafujisaki.androidplayground.sample.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStore

val Context.myPersonProtoDataStore: DataStore<MyPerson> by dataStore(
    fileName = "my_person.pb",
    serializer = MyPersonSerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { MyPerson.getDefaultInstance() },
)

object ProtoDataStoreSample {
    suspend fun set(
        context: Context,
        name: String,
        age: Int,
    ) {
        context.myPersonProtoDataStore.updateData {
            myPerson {
                this.name = name
                this.age = age
            }
        }
    }

    suspend fun updateName(
        context: Context,
        name: String,
    ) {
        context.myPersonProtoDataStore.updateData {
            it.copy {
                this.name = name
            }
        }
    }

    suspend fun clear(context: Context) {
        context.myPersonProtoDataStore.updateData {
            MyPerson.getDefaultInstance()
        }
    }
}
