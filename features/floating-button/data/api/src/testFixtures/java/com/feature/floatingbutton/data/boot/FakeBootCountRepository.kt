package com.feature.floatingbutton.data.boot

/** An in-memory [BootCountRepository] holding [count]. */
class FakeBootCountRepository(var count: Int? = null) : BootCountRepository {
    override suspend fun lastBootCount() = count

    override suspend fun setLastBootCount(count: Int) {
        this.count = count
    }
}
