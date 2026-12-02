package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ActivationCode
import com.example.data.model.ConnectionSession
import com.example.data.model.VlessConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ActivationCode::class, ConnectionSession::class, VlessConfig::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun activationCodeDao(): ActivationCodeDao
    abstract fun connectionLogDao(): ConnectionLogDao
    abstract fun vlessConfigDao(): VlessConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mr_sanie_vpn.db"
                ).addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialCodes(database.activationCodeDao())
                        populateInitialVless(database.vlessConfigDao())
                    }
                }
            }
        }

        suspend fun populateInitialCodes(dao: ActivationCodeDao) {
            val sampleCodes = listOf(
                    ActivationCode(
                        code = "TRIAL-SANIE99VIP24K",
                        planTitle = "MR SANIE 100GB VIP",
                        dataAllowanceMb = 100L * 1024,
                        validityDays = 30,
                        createdBy = "Admin Mahumane",
                        notes = "Pre-loaded VIP voucher for South Africa VPN"
                    ),
                    ActivationCode(
                        code = "TRIAL-CELLCSPECIAL1",
                        planTitle = "Cell C 50GB Mahumane Special",
                        dataAllowanceMb = 50L * 1024,
                        validityDays = 25,
                        createdBy = "Admin Mahumane",
                        notes = "Holiday data special 1v1 video call"
                    ),
                    ActivationCode(
                        code = "TRIAL-180GBPROMAX9",
                        planTitle = "MR SANIE 180GB MEGA",
                        dataAllowanceMb = 180L * 1024,
                        validityDays = 30,
                        createdBy = "Admin Mahumane",
                        notes = "High-priority unlimited bundle"
                    ),
                    ActivationCode(
                        code = "TRIAL-FREESA7DAYPASS",
                        planTitle = "10GB Weekly Pass",
                        dataAllowanceMb = 10L * 1024,
                        validityDays = 7,
                        createdBy = "Admin Mahumane",
                        notes = "7-day instant starter code"
                    )
                )
                dao.insertCodes(sampleCodes)
            }

            suspend fun populateInitialVless(dao: VlessConfigDao) {
                val sampleVless = listOf(
                    VlessConfig(
                        name = "Cell C Mahumane Ultra VLESS",
                        targetNetwork = "Cell C 🇿🇦",
                        vlessUri = "vless://4a8e2b10-91c3-4d7a-80e2-63b7e8d02c41@102.165.34.12:443?encryption=none&security=tls&sni=cellc.co.za&type=ws&path=%2Fvless-cellc#CellC-Special-SA",
                        serverAddress = "102.165.34.12",
                        port = 443,
                        uuid = "4a8e2b10-91c3-4d7a-80e2-63b7e8d02c41",
                        sniHost = "cellc.co.za",
                        path = "/vless-cellc",
                        isActive = true
                    ),
                    VlessConfig(
                        name = "MTN Fast Direct VLESS",
                        targetNetwork = "MTN 🇿🇦",
                        vlessUri = "vless://8c7d1e34-55f2-4a1b-9e8c-123456789abc@102.165.78.89:443?encryption=none&security=tls&sni=mtn.co.za&type=ws&path=%2Fvless-mtn#MTN-Direct-SA",
                        serverAddress = "102.165.78.89",
                        port = 443,
                        uuid = "8c7d1e34-55f2-4a1b-9e8c-123456789abc",
                        sniHost = "mtn.co.za",
                        path = "/vless-mtn",
                        isActive = true
                    ),
                    VlessConfig(
                        name = "Telkom MoBiz Zero-Rate VLESS",
                        targetNetwork = "Telkom 🇿🇦",
                        vlessUri = "vless://7e2d9a44-1234-5678-abcd-ef0123456789@102.165.112.5:443?encryption=none&security=tls&sni=telkom.co.za&type=ws&path=%2Fvless-telkom#Telkom-MoBiz-SA",
                        serverAddress = "102.165.112.5",
                        port = 443,
                        uuid = "7e2d9a44-1234-5678-abcd-ef0123456789",
                        sniHost = "telkom.co.za",
                        path = "/vless-telkom",
                        isActive = true
                    ),
                    VlessConfig(
                        name = "Vodacom SA VIP VLESS",
                        targetNetwork = "Vodacom 🇿🇦",
                        vlessUri = "vless://1a2b3c4d-9876-5432-10fe-dcba98765432@102.165.199.41:443?encryption=none&security=tls&sni=vodacom.co.za&type=ws&path=%2Fvless-vodacom#Vodacom-SA-VIP",
                        serverAddress = "102.165.199.41",
                        port = 443,
                        uuid = "1a2b3c4d-9876-5432-10fe-dcba98765432",
                        sniHost = "vodacom.co.za",
                        path = "/vless-vodacom",
                        isActive = true
                    )
                )
                sampleVless.forEach { dao.insertConfig(it) }
            }
        }
    }
