package me.bookk.feature.business.data.remote.api

import io.ktor.resources.Resource
import kotlin.uuid.Uuid

object BusinessRouting {
    @Resource("api")
    class Api {

        @Resource("/business")
        class Business(
            val parent: Api = Api(),
        ) {
            @Resource("/mine")
            class Mine(
                val parent: Business = Business(),
            )

            @Resource("/bulk")
            class Bulk(
                val parent: Business = Business(),
            )

            @Resource("/link/{name}")
            class LinkName(
                val parent: Business = Business(),
                val name: String,
            )

            @Resource("/{id}")
            class Id(
                val parent: Business = Business(),
                val id: Uuid,
            ) {
                @Resource("/export")
                class Export(
                    val parent: Id,
                ) {
                    @Resource("/download")
                    class Download(
                        val parent: Export,
                    )
                }

                @Resource("/dashboard")
                class Dashboard(
                    val parent: Id,
                )

                @Resource("/link")
                class Link(
                    val parent: Id,
                )

                @Resource("/logo")
                class Logo(
                    val parent: Id,
                    val version: String? = null,
                )
            }
        }

        @Resource("/business/{businessId}/clients")
        class Clients(
            val parent: Api = Api(),
            val businessId: Uuid,
        ) {
            @Resource("/{id}")
            class Id(
                val parent: Clients,
                val id: Uuid,
            )
        }
    }
}
