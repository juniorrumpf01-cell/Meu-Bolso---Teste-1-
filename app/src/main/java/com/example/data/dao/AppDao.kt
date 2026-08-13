package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Cartao
import com.example.data.model.Gasto
import com.example.data.model.GastoFixo
import com.example.data.model.Recebimento
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- RECEBIMENTOS ---
    @Query("SELECT * FROM recebimentos ORDER BY dayOfMonth ASC, id ASC")
    fun getAllRecebimentos(): Flow<List<Recebimento>>

    @Query("SELECT * FROM recebimentos WHERE id = :id LIMIT 1")
    suspend fun getRecebimentoById(id: Long): Recebimento?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecebimento(recebimento: Recebimento): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecebimentos(recebimentos: List<Recebimento>): List<Long>

    @Update
    suspend fun updateRecebimento(recebimento: Recebimento)

    @Delete
    suspend fun deleteRecebimento(recebimento: Recebimento)

    @Query("DELETE FROM recebimentos WHERE id = :id")
    suspend fun deleteRecebimentoById(id: Long)

    // --- CARTÕES ---
    @Query("SELECT * FROM cartoes ORDER BY name ASC")
    fun getAllCartoes(): Flow<List<Cartao>>

    @Query("SELECT * FROM cartoes WHERE id = :id LIMIT 1")
    suspend fun getCartaoById(id: Long): Cartao?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartao(cartao: Cartao): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartoes(cartoes: List<Cartao>): List<Long>

    @Update
    suspend fun updateCartao(cartao: Cartao)

    @Delete
    suspend fun deleteCartao(cartao: Cartao)

    @Query("DELETE FROM cartoes WHERE id = :id")
    suspend fun deleteCartaoById(id: Long)

    // --- GASTOS ---
    @Query("SELECT * FROM gastos ORDER BY date DESC, id DESC")
    fun getAllGastos(): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE date LIKE :yearMonthPrefix || '%' ORDER BY date DESC, id DESC")
    fun getGastosByMonth(yearMonthPrefix: String): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE cardId = :cardId ORDER BY date DESC")
    fun getGastosByCard(cardId: Long): Flow<List<Gasto>>

    @Query("SELECT * FROM gastos WHERE id = :id LIMIT 1")
    suspend fun getGastoById(id: Long): Gasto?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGasto(gasto: Gasto): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGastos(gastos: List<Gasto>): List<Long>

    @Update
    suspend fun updateGasto(gasto: Gasto)

    @Delete
    suspend fun deleteGasto(gasto: Gasto)

    @Query("DELETE FROM gastos WHERE id = :id")
    suspend fun deleteGastoById(id: Long)

    @Query("DELETE FROM gastos WHERE parentInstallmentGroupId = :groupId")
    suspend fun deleteGastosByGroupId(groupId: String)

    // --- GASTOS FIXOS ---
    @Query("SELECT * FROM gastos_fixos ORDER BY dayOfMonth ASC")
    fun getAllGastosFixos(): Flow<List<GastoFixo>>

    @Query("SELECT * FROM gastos_fixos WHERE id = :id LIMIT 1")
    suspend fun getGastoFixoById(id: Long): GastoFixo?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGastoFixo(gastoFixo: GastoFixo): Long

    @Update
    suspend fun updateGastoFixo(gastoFixo: GastoFixo)

    @Delete
    suspend fun deleteGastoFixo(gastoFixo: GastoFixo)

    @Query("DELETE FROM gastos_fixos WHERE id = :id")
    suspend fun deleteGastoFixoById(id: Long)
}
