package io.split.android.client.service.synchronizer.mysegments;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import io.split.android.client.api.Key;
import io.split.android.client.service.mysegments.MySegmentUpdateParams;

public class MySegmentsSynchronizerRegistryImplTest {

    private MySegmentsSynchronizerRegistryImpl mRegistry;

    @Before
    public void setUp() {
        mRegistry = new MySegmentsSynchronizerRegistryImpl();
    }

    @Test
    public void loadMySegmentsFromCacheGetCalledInEveryRegisteredSync() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.loadMySegmentsFromCache();

        verify(syncMock).loadMySegmentsFromCache();
    }

    @Test
    public void synchronizeMySegmentsGetCalledInEveryRegisteredSync() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.synchronizeMySegments();

        verify(syncMock).synchronizeMySegments();
    }

    @Test
    public void forceMySegmentsSyncGetCalledInEveryRegisteredSync() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);
        MySegmentUpdateParams params = new MySegmentUpdateParams(4L, 1L, 2L);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.forceMySegmentsSync(params);

        verify(syncMock).forceMySegmentsSync(params);
    }

    @Test
    public void destroyGetCalledInEveryRegisteredSync() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.destroy();

        verify(syncMock).destroy();
    }

    @Test
    public void scheduleSegmentsSyncTaskGetCalledInEveryRegisteredSync() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.scheduleSegmentsSyncTask();

        verify(syncMock).scheduleSegmentsSyncTask();
    }

    @Test
    public void submitMySegmentsLoadingTaskGetCalledInEveryRegisteredSync() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.submitMySegmentsLoadingTask();

        verify(syncMock).submitMySegmentsLoadingTask();
    }

    @Test
    public void stopPeriodicFetchingGetCalledInEveryRegisteredSync() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.stopPeriodicFetching();

        verify(syncMock).stopPeriodicFetching();
    }

    @Test
    public void unregisterStopsTasksBeforeRemovingSync() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.unregisterMySegmentsSynchronizer(new Key("key"));

        verify(syncMock).stopPeriodicFetching();
        verify(syncMock).destroy();
    }

    @Test
    public void callLoadSegmentsFromCacheForNewlyRegisteredSyncIfNecessary() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);
        MySegmentsSynchronizer syncMock2 = mock(MySegmentsSynchronizer.class);
        MySegmentsSynchronizer syncMock3 = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.loadMySegmentsFromCache();
        mRegistry.registerMySegmentsSynchronizer(new Key("new_key"), syncMock2);
        mRegistry.registerMySegmentsSynchronizer(new Key("new_key"), syncMock3);

        verify(syncMock2).loadMySegmentsFromCache();
        verify(syncMock3).loadMySegmentsFromCache();
    }

    @Test
    public void callSynchronizeMySegmentsForNewlyRegisteredSyncIfNecessary() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);
        MySegmentsSynchronizer syncMock2 = mock(MySegmentsSynchronizer.class);
        MySegmentsSynchronizer syncMock3 = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.synchronizeMySegments();
        mRegistry.registerMySegmentsSynchronizer(new Key("new_key"), syncMock2);
        mRegistry.registerMySegmentsSynchronizer(new Key("new_key"), syncMock3);

        verify(syncMock2).synchronizeMySegments();
        verify(syncMock3).synchronizeMySegments();
    }

    @Test
    public void callScheduleSegmentsSyncTaskForNewlyRegisteredSyncIfNecessary() {
        MySegmentsSynchronizer syncMock = mock(MySegmentsSynchronizer.class);
        MySegmentsSynchronizer syncMock2 = mock(MySegmentsSynchronizer.class);
        MySegmentsSynchronizer syncMock3 = mock(MySegmentsSynchronizer.class);

        mRegistry.registerMySegmentsSynchronizer(new Key("key"), syncMock);
        mRegistry.scheduleSegmentsSyncTask();
        mRegistry.registerMySegmentsSynchronizer(new Key("new_key"), syncMock2);
        mRegistry.registerMySegmentsSynchronizer(new Key("new_key"), syncMock3);

        verify(syncMock2).scheduleSegmentsSyncTask();
        verify(syncMock3).scheduleSegmentsSyncTask();
    }

    @Test
    public void newSynchronizerIsSynchronizedWhenRegisteredDuringRegistrySync() throws Exception {
        Key initialKey = keyWithBucket(8);
        Key lateKey = keyWithBucket(7);

        MySegmentsSynchronizer lateSync = runRegistrationDuringSync(initialKey, lateKey);

        verify(lateSync).synchronizeMySegments();
    }

    @Test
    public void newSynchronizerIsSynchronizedExactlyOnceWhenRegisteredIntoBucketBeingIterated() throws Exception {
        // The existing collision chain keeps the iterator linked to this bucket, so an
        // unlocked late registration is visited after the initial synchronizer is released.
        Key initialKey = keyWithBucket(8, "initial-key-");
        Key nextKey = keyWithBucket(8, "next-key-");
        Key lateKey = keyWithBucket(8, "late-key-");

        MySegmentsSynchronizer lateSync = runRegistrationDuringSync(initialKey, lateKey, nextKey);

        verify(lateSync).synchronizeMySegments();
    }

    private MySegmentsSynchronizer runRegistrationDuringSync(Key initialKey, Key lateKey) throws Exception {
        return runRegistrationDuringSync(initialKey, lateKey, null);
    }

    private MySegmentsSynchronizer runRegistrationDuringSync(Key initialKey, Key lateKey, Key nextKey) throws Exception {
        MySegmentsSynchronizer initialSync = mock(MySegmentsSynchronizer.class);
        MySegmentsSynchronizer lateSync = mock(MySegmentsSynchronizer.class);
        CountDownLatch initialSyncStarted = new CountDownLatch(1);
        CountDownLatch finishInitialSync = new CountDownLatch(1);
        doAnswer(invocation -> {
            initialSyncStarted.countDown();
            if (!finishInitialSync.await(10, TimeUnit.SECONDS)) {
                throw new AssertionError("Timed out waiting to finish the initial synchronizer");
            }
            return null;
        }).when(initialSync).synchronizeMySegments();
        mRegistry.registerMySegmentsSynchronizer(initialKey, initialSync);
        MySegmentsSynchronizer nextSync = null;
        if (nextKey != null) {
            nextSync = mock(MySegmentsSynchronizer.class);
            mRegistry.registerMySegmentsSynchronizer(nextKey, nextSync);
        }

        FutureTask<Void> syncTask = new FutureTask<>(() -> {
            mRegistry.synchronizeMySegments();
            return null;
        });
        FutureTask<Void> registrationTask = new FutureTask<>(() -> {
            mRegistry.registerMySegmentsSynchronizer(lateKey, lateSync);
            return null;
        });
        Thread syncThread = new Thread(syncTask, "registry-sync");
        Thread registrationThread = new Thread(registrationTask, "registry-registration");

        try {
            try {
                syncThread.start();
                assertTrue("Initial synchronizer was not entered", initialSyncStarted.await(5, TimeUnit.SECONDS));
                registrationThread.start();
                awaitRegistrationBlockedOrComplete(registrationThread, registrationTask);
            } finally {
                finishInitialSync.countDown();
            }
            syncTask.get(5, TimeUnit.SECONDS);
            registrationTask.get(5, TimeUnit.SECONDS);
        } finally {
            finishInitialSync.countDown();
            syncThread.join(TimeUnit.SECONDS.toMillis(5));
            registrationThread.join(TimeUnit.SECONDS.toMillis(5));
        }
        if (syncThread.isAlive() || registrationThread.isAlive()) {
            throw new AssertionError("Registry test threads did not finish");
        }
        if (nextSync != null) {
            verify(nextSync).synchronizeMySegments();
        }
        return lateSync;
    }

    private static void awaitRegistrationBlockedOrComplete(Thread registrationThread,
                                                            FutureTask<Void> registrationTask) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            if (registrationThread.getState() == Thread.State.BLOCKED || registrationTask.isDone()) {
                return;
            }
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(1));
        }
        throw new AssertionError("Registration neither blocked nor completed during registry sync");
    }

    private static Key keyWithBucket(int bucket) {
        return keyWithBucket(bucket, "race-key-");
    }

    private static Key keyWithBucket(int bucket, String prefix) {
        for (int i = 0; i < 1000; i++) {
            Key candidate = new Key(prefix + i);
            if (bucket(candidate) == bucket) {
                return candidate;
            }
        }
        throw new AssertionError("Could not find a key for bucket " + bucket);
    }

    private static int bucket(Key key) {
        int hash = key.hashCode();
        // A new ConcurrentHashMap has 16 buckets and iterates them in ascending order.
        return (hash ^ (hash >>> 16)) & 15;
    }
}
