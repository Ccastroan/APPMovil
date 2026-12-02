package com.example.dsy1105_009v_2026.repository

import com.example.dsy1105_009v_2026.data.UsuarioDao
import com.example.dsy1105_009v_2026.model.Rol
import com.example.dsy1105_009v_2026.model.UsuarioEntity
import kotlinx.coroutines.flow.Flow

class AuthRepository(private val dao: UsuarioDao) {

    suspend fun login(username: String, password: String): UsuarioEntity? {
        dao.insertarTodos(usuariosDemo)
        return dao.buscar(username, password)
    }

    fun tecnicos(): Flow<List<UsuarioEntity>> = dao.observarPorRol(Rol.TECNICO.name)

    companion object {
        val usuariosDemo = listOf(
            UsuarioEntity("cliente1", "Panadería Los Robles", "123", Rol.CLIENTE),
            UsuarioEntity("cliente2", "Taller Mecánico Sur", "123", Rol.CLIENTE),
            UsuarioEntity("admin", "Coordinación", "123", Rol.ADMIN),
            UsuarioEntity("tecnico1", "Técnico Uno", "123", Rol.TECNICO),
            UsuarioEntity("tecnico2", "Técnico Dos", "123", Rol.TECNICO)
        )
    }
}
