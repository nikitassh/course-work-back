package com.businessassistant.services

import com.businessassistant.data.repositories.ClientRepository
import com.businessassistant.domain.models.Client

class ClientService(private val clientRepository: ClientRepository) {

    suspend fun getAllClients(userId: Int): List<Client> {
        return clientRepository.findAllByUser(userId)
    }

    suspend fun getClientById(id: Int, userId: Int): Client {
        val client = clientRepository.findById(id) ?: throw NotFoundException("Client with id $id not found")
        if (client.userId != userId) throw ForbiddenException("You do not have access to this client")
        return client
    }

    suspend fun createClient(
        userId: Int,
        name: String,
        email: String? = null,
        phone: String? = null,
        company: String? = null,
        notes: String? = null
    ): Client {
        if (name.isBlank()) throw ValidationException("Name cannot be blank")
        return clientRepository.create(userId, name, email, phone, company, notes)
    }

    suspend fun updateClient(
        id: Int,
        userId: Int,
        name: String? = null,
        email: String? = null,
        phone: String? = null,
        company: String? = null,
        notes: String? = null
    ): Client {
        val client = clientRepository.findById(id) ?: throw NotFoundException("Client with id $id not found")
        if (client.userId != userId) throw ForbiddenException("You do not have access to this client")
        return clientRepository.update(id, name, email, phone, company, notes)
            ?: throw NotFoundException("Client with id $id not found")
    }

    suspend fun deleteClient(id: Int, userId: Int) {
        val client = clientRepository.findById(id) ?: throw NotFoundException("Client with id $id not found")
        if (client.userId != userId) throw ForbiddenException("You do not have access to this client")
        clientRepository.delete(id)
    }
}
