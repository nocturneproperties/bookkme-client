package me.bookk.feature.authorization.data.remote.api

import io.ktor.resources.Resource

internal object AuthRouting {
    @Resource("api")
    class Api {

        @Resource("/auth")
        class Auth(
            val parent: Api = Api(),
        ) {

            @Resource("/sign_in")
            class SignIn(
                val parent: Auth = Auth(),
            )

            @Resource("/sign_up")
            class SignUp(
                val parent: Auth = Auth(),
            )

            @Resource("/demo")
            class Demo(
                val parent: Auth = Auth(),
            ) {
                @Resource("/upgrade")
                class Upgrade(
                    val parent: Demo = Demo(),
                ) {
                    @Resource("/challenge")
                    class Challenge(
                        val parent: Upgrade = Upgrade(),
                    )
                }
            }

            @Resource("/recovery")
            class Recovery(
                val parent: Auth = Auth(),
            ) {
                @Resource("/start")
                class Start(
                    val parent: Recovery = Recovery(),
                )

                @Resource("/challenge")
                class Challenge(
                    val parent: Recovery = Recovery(),
                )

                @Resource("/finish")
                class Finish(
                    val parent: Recovery = Recovery(),
                )
            }

            @Resource("/telegram")
            class Telegram(
                val parent: Auth = Auth(),
            ) {
                @Resource("/sign_in")
                class SignIn(
                    val parent: Telegram = Telegram(),
                )

                @Resource("/confirm_action")
                class ConfirmAction(
                    val parent: Telegram = Telegram(),
                ) {
                    @Resource("/start")
                    class Start(
                        val parent: ConfirmAction = ConfirmAction(),
                    )
                }
            }

            @Resource("/passkey")
            class PassKey(
                val parent: Auth = Auth(),
            ) {
                @Resource("/sign_in/challenge")
                class SignInChallenge(
                    val parent: PassKey = PassKey(),
                )

                @Resource("/sign_up/challenge")
                class SignUpChallenge(
                    val parent: PassKey = PassKey(),
                )

                @Resource("/add/challenge")
                class AddChallenge(
                    val parent: PassKey = PassKey(),
                )

                @Resource("/add/finish")
                class AddFinish(
                    val parent: PassKey = PassKey(),
                )

                @Resource("{id}")
                class Id(
                    val parent: PassKey = PassKey(),
                    val id: Long,
                )
            }

            @Resource("/passkey/confirm_action")
            class ConfirmAction(
                val parent: Auth = Auth(),
            )

            @Resource("/email")
            class Email(
                val parent: Auth = Auth(),
            ) {
                @Resource("/confirm")
                class Confirm(
                    val parent: Email = Email(),
                )
            }

            @Resource("/cache_key")
            class CacheKey(
                val parent: Auth = Auth(),
            )

            @Resource("/refresh")
            class Refresh(
                val parent: Auth = Auth(),
            )

            @Resource("/session")
            class SignOut(
                val parent: Auth = Auth(),
            )

            @Resource("/account")
            class Account(
                val parent: Auth = Auth(),
            ) {
                @Resource("/deletion")
                class Deletion(
                    val parent: Account = Account(),
                )
            }
        }

        @Resource("/user")
        class User(
            val parent: Api = Api(),
        ) {

            @Resource("/me")
            class Me(
                val parent: User = User(),
            )
        }
    }
}
