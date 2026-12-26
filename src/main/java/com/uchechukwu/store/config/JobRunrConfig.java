package com.uchechukwu.store.config;

import org.jobrunr.configuration.JobRunr;
import org.jobrunr.scheduling.JobScheduler;
import org.jobrunr.server.BackgroundJobServerConfiguration;
import org.jobrunr.storage.StorageProvider;
import org.jobrunr.storage.StorageProviderUtils.DatabaseOptions;
import org.jobrunr.storage.sql.common.SqlStorageProviderFactory;
import org.jobrunr.storage.sql.mariadb.MariaDbStorageProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.UUID;

@Configuration
public class JobRunrConfig {

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.data.redis.url}")
    private String Url;

    @Value("${org.jobrunr.dashboard.enabled}")
    private boolean enableDashboard;

    @Value("${server.port}")
    private int serverPort;

    @Bean
    public StorageProvider databaseStorageProvider(DataSource dataSource) {
        if (datasourceUrl != null && (datasourceUrl.contains("tidbcloud.com") || datasourceUrl.startsWith("jdbc:mariadb:"))) {
            return new MariaDbStorageProvider(dataSource, DatabaseOptions.SKIP_CREATE);
        }
        return SqlStorageProviderFactory
                .using(dataSource, null, DatabaseOptions.SKIP_CREATE);
    }

    @Bean
    public JobScheduler jobScheduler(StorageProvider databaseStorageProvider, ApplicationContext applicationContext) {
        return JobRunr.configure()
                .useStorageProvider(databaseStorageProvider)
                .useJobActivator(applicationContext::getBean)
                .useBackgroundJobServer()
                .initialize()
                .getJobScheduler();
    }

    private BackgroundJobServerConfiguration getServerOptions() {
        var uniqueServerId = generateUniqueServerId();

        return BackgroundJobServerConfiguration
                .usingStandardBackgroundJobServerConfiguration()
                .andId(uniqueServerId)
                .andWorkerCount(5)
                .andPollIntervalInSeconds(15)
                .andDeleteSucceededJobsAfter(Duration.ZERO);
    }

    private UUID generateUniqueServerId() {
        try {
            String host = InetAddress.getLocalHost().getHostName();
            return UUID.nameUUIDFromBytes(host.getBytes());
        } catch (UnknownHostException e) {
            return UUID.randomUUID();
        }
    }
}
