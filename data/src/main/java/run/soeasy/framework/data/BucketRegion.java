package run.soeasy.framework.data;

public interface BucketRegion<K, V> extends Bucket<K, Bucket<K, V>> {
}
