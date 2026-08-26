package quang.app.luckymoney

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import quang.app.luckymoney.data.repository.AppRepository

@InstallIn(SingletonComponent::class)
@Module
object AppModule {

//    @Provides
//    @Singleton
//    fun provideAppRepository(): AppRepository {
//        return AppRepository()
//    }
}
