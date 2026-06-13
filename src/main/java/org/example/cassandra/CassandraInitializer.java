package org.example.cassandra;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.cassandra.config.DatabaseDescriptor;
import org.apache.cassandra.db.marshal.SetType;
import org.apache.cassandra.db.marshal.UTF8Type;
import org.apache.cassandra.dht.Murmur3Partitioner;
import org.apache.cassandra.schema.ColumnMetadata;
import org.apache.cassandra.schema.TableMetadata;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CassandraInitializer {

    public static void initializeCassandra() {
        try {
            DatabaseDescriptor.toolInitialization();
        } catch (Exception e) {
            log.error("Failed to initialize Cassandra.", e);
            throw new RuntimeException(e);
        }
    }

    public static TableMetadata createTableMetaData(String keyspace, String table) {
        ColumnMetadata username = ColumnMetadata.regularColumn(keyspace, table, "username", UTF8Type.instance);
        ColumnMetadata timestamp = ColumnMetadata.regularColumn(keyspace, table, "timestamp", UTF8Type.instance);
        SetType<String> setType = SetType.getInstance(UTF8Type.instance, true);
        ColumnMetadata information = ColumnMetadata.regularColumn(keyspace, table, "information", setType);
        return TableMetadata.builder(keyspace, table)
                .partitioner(new Murmur3Partitioner())
                .addPartitionKeyColumn(username.name, username.type)
                .addClusteringColumn(timestamp.name, timestamp.type)
                .addRegularColumn(information.name, information.type)
                .build();
    }
}
