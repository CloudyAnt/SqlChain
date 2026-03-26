package cn.itscloudy.sqlchain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * 集合龙套类<p>
 *
 * @author chaijiaqi
 */
public class CollectionUtil {

    private CollectionUtil() {
    }

    public static <O, K, V> Map<K, V> mapIterable(Iterable<O> iterable, Function<O, K> keyMapper,
                                                  Function<O, V> valueMapper) {
        HashMap<K, V> map = new HashMap<>();
        for (O o : iterable) {
            map.put(keyMapper.apply(o), valueMapper.apply(o));
        }
        return map;
    }

    public static <O, K> Map<K, O> mapIterable(Iterable<O> iterable, Function<O, K> keyMapper) {
        HashMap<K, O> map = new HashMap<>();
        for (O o : iterable) {
            map.put(keyMapper.apply(o), o);
        }
        return map;
    }

    /**
     * 将集合映射为 Map<p>
     * Collectors 的 toMap 方法基于 HashMap 的 merge，merge 方法不允许 null 键值。所以这里使用一般方法创建 Map
     *
     * @param array       数组
     * @param keyMapper   key 映射器
     * @param valueMapper value 映射器
     * @return 映射出的 HashMap
     * @see Collectors#toMap(Function, Function)
     * @see HashMap#merge(Object, Object, BiFunction)
     */
    public static <O, K, V> Map<K, V> map(O[] array, Function<O, K> keyMapper,
                                          Function<O, V> valueMapper) {
        HashMap<K, V> map = new HashMap<>(array.length);
        for (O o : array) {
            map.put(keyMapper.apply(o), valueMapper.apply(o));
        }
        return map;
    }


    /**
     * 将集合映射为 Map<p>
     * Collectors 的 toMap 方法基于 HashMap 的 merge，merge 方法不允许 null 键值。所以这里使用一般方法创建 Map
     *
     * @param collection  集合
     * @param keyMapper   key 映射器
     * @param valueMapper value 映射器
     * @return 映射出的 HashMap
     * @see Collectors#toMap(Function, Function)
     * @see HashMap#merge(Object, Object, BiFunction)
     */
    public static <O, K, V> Map<K, V> map(Collection<O> collection, Function<O, K> keyMapper,
                                          Function<O, V> valueMapper) {
        HashMap<K, V> map = new HashMap<>(collection.size());
        for (O o : collection) {
            map.put(keyMapper.apply(o), valueMapper.apply(o));
        }
        return map;
    }


    /**
     * 将集合映射为 Map<p>
     * 原对象作为 Map 的 value
     *
     * @see #map(Object[], Function)
     */
    public static <O, K> Map<K, O> map(O[] array, Function<O, K> keyMapper) {
        return map(array, keyMapper, v -> v);
    }

    /**
     * 将集合映射为 Map<p>
     * 原对象作为 Map 的 value
     *
     * @see #map(Collection, Function, Function)
     */
    public static <O, K> Map<K, O> map(Collection<O> collection, Function<O, K> keyMapper) {
        return map(collection, keyMapper, v -> v);
    }

    /**
     * 分类
     */
    public static <O, K> Map<K, List<O>> classify(Collection<O> collection, Function<O, K> keyMapper) {
        return classify(collection, keyMapper, o -> o);
    }

    /**
     * 分类
     */
    public static <O, K, V> Map<K, List<V>> classify(Collection<O> collection, Function<O, K> keyMapper,
                                                     Function<O, V> valueMapper) {
        Set<K> keys = set(collection, keyMapper);
        HashMap<K, List<V>> map = new HashMap<>(keys.size());
        return classify(collection, keyMapper, valueMapper, keys, map);
    }

    /**
     * 分类并保持顺序
     */
    public static <O, K> Map<K, List<O>> orderedClassify(List<O> collection, Function<O, K> keyMapper) {
        return orderedClassify(collection, keyMapper, o -> o);
    }

    /**
     * 分类并保持顺序
     */
    public static <O, K, V> Map<K, List<V>> orderedClassify(List<O> collection, Function<O, K> keyMapper,
                                                            Function<O, V> valueMapper) {
        Set<K> keys = orderedSet(collection, keyMapper);
        LinkedHashMap<K, List<V>> map = new LinkedHashMap<>(keys.size());
        return classify(collection, keyMapper, valueMapper, keys, map);
    }

    private static <O, K, V, M extends Map<K, List<V>>> M
    classify(Collection<O> collection, Function<O, K> keyMapper, Function<O, V> valueMapper, Set<K> keys, M map) {
        for (K key : keys) {
            map.put(key, new ArrayList<>());
        }

        for (O o : collection) {
            K key = keyMapper.apply(o);
            map.get(key).add(valueMapper.apply(o));
        }
        return map;
    }

    /**
     * 将集合映射为 List<p>
     * stream 执行效率略低，且针对简单需求可阅读性并不高
     *
     * @param collection 集合
     * @param bMapper    b 映射器
     * @return 映射出的 List
     */
    public static <A, B> List<B> list(Collection<A> collection, Function<A, B> bMapper) {
        ArrayList<B> list = new ArrayList<>(collection.size());
        for (A a : collection) {
            list.add(bMapper.apply(a));
        }

        return list;
    }

    /**
     * 将数组映射为 List<p>
     * stream 执行效率略低，且针对简单需求可阅读性并不高
     *
     * @param as      数组
     * @param bMapper b 映射器
     * @return 映射出的 List
     */
    public static <A, B> List<B> list(A[] as, Function<A, B> bMapper) {
        ArrayList<B> list = new ArrayList<>();
        for (A a : as) {
            list.add(bMapper.apply(a));
        }
        return list;
    }

    /**
     * 将集合映射为 List<p>
     * 跳过指定条件的项
     *
     * @param collection 集合
     * @param bMapper    b 映射器
     * @param predicate  判断是否添加
     * @return 映射出的 List
     */
    public static <A, B> List<B> list(Collection<A> collection, Function<A, B> bMapper, Predicate<A> predicate) {
        ArrayList<B> list = new ArrayList<>(collection.size());
        for (A a : collection) {
            if (predicate.test(a)) {
                list.add(bMapper.apply(a));
            }
        }

        return list;
    }

    /**
     * 将集合映射为 List<p>
     *
     * @param collection 集合
     * @param bsMapper   b 集合映射器
     * @return 映射出的 List
     */
    public static <A, B> List<B> flatList(Collection<A> collection, Function<A, Collection<B>> bsMapper) {
        ArrayList<B> list = new ArrayList<>(collection.size());
        for (A a : collection) {
            list.addAll(bsMapper.apply(a));
        }
        return list;
    }


    /**
     * 将集合映射为 Set<p>
     *
     * @param collection 集合
     * @param bMapper    b 映射器
     * @return 映射出的 set
     * @see #list(Collection, Function)
     */
    public static <A, B> Set<B> set(Collection<A> collection, Function<A, B> bMapper) {
        HashSet<B> set = new HashSet<>(collection.size());
        for (A a : collection) {
            set.add(bMapper.apply(a));
        }

        return set;
    }

    /**
     * 将集合映射为 Set<p>
     *
     * @param collection 集合
     * @param bMapper    b 映射器
     * @return 映射出的 set
     * @see #list(Collection, Function)
     */
    public static <A, B> Set<B> orderedSet(List<A> collection, Function<A, B> bMapper) {
        LinkedHashSet<B> set = new LinkedHashSet<>(collection.size());
        for (A a : collection) {
            set.add(bMapper.apply(a));
        }

        return set;
    }

    /**
     * 将集合映射为 Set<p>
     *
     * @param collection 集合
     * @param bsMapper   b 集合映射器
     * @return 映射出的 List
     */
    public static <A, B> Set<B> flatSet(Collection<A> collection, Function<A, Collection<B>> bsMapper) {
        HashSet<B> set = new HashSet<>(collection.size());
        for (A a : collection) {
            set.addAll(bsMapper.apply(a));
        }
        return set;
    }

    /**
     * 循环获取子列表 <p>
     * 数量不足时，从起始截取对应数量
     *
     * @param list   原列表
     * @param from   起点
     * @param amount 数量
     * @return 子列表
     */
    public static <A> List<A> cyclicSubList(List<A> list, int from, int amount) {
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        int collectionSize = list.size();
        from = from % collectionSize;
        int to = from + amount;

        List<A> sub = list.subList(from, Math.min(collectionSize, to));
        while (sub.size() < amount) {
            sub.addAll(list.subList(0, Math.min(collectionSize, amount - sub.size())));
        }
        return sub;
    }

    /**
     * 获取子列表 <p>
     * 自动判断界限
     *
     * @param list   原列表
     * @param from   起点
     * @param amount 数量
     * @return 子列表
     */
    public static <A> List<A> subAmount(List<A> list, int from, int amount) {
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        int collectionSize = list.size();
        int to = from + amount;
        return list.subList(Math.min(collectionSize, from), Math.min(collectionSize, to));
    }

    /**
     * 从数组中获取列表 <p>
     * 自动判断界限
     *
     * @param array  原数组
     * @param from   起点
     * @param amount 数量
     * @return 列表
     */
    public static <A> List<A> subAmount(A[] array, int from, int amount) {
        if (array.length == 0) {
            return Collections.emptyList();
        }

        int arrayLength = array.length;
        int to = from + amount;
        return Arrays.asList(array).subList(Math.min(arrayLength, from), Math.min(arrayLength, to));
    }

    /**
     * 取集合的交集
     *
     * @param collection      集合
     * @param otherCollection 另一个集合
     * @return 交集
     */
    public static <A> List<A> intersect(Collection<A> collection, Collection<A> otherCollection) {
        return collection.stream()
                .distinct()
                .filter(otherCollection::contains)
                .collect(Collectors.toList());
    }

    /**
     * 取差集
     *
     * @param collection      集合
     * @param otherCollection 另一个集合
     * @return 差集
     */
    public static <A> List<A> difference(Collection<A> collection, Collection<A> otherCollection) {
        ArrayList<A> collectionList = new ArrayList<>(collection);
        for (A a : otherCollection) {
            collectionList.remove(a);
        }
        return collectionList;
    }

    /**
     * 取差集
     *
     * @param collection      集合
     * @param otherCollection 另一个集合
     * @return 差集
     */
    public static <A, C extends Comparable<? super C>> DifferenceResult<A>
    difference(Collection<A> collection, Collection<A> otherCollection, Function<A, C> acMapper) {
        return difference(collection, otherCollection, acMapper, acMapper);
    }


    /**
     * 取差集
     *
     * @param collection      集合
     * @param otherCollection 另一个集合
     * @return 差集
     */
    public static <A, B, C extends Comparable<? super C>> DifferenceResult<A>
    difference(Collection<A> collection, Collection<B> otherCollection, Function<A, C> acMapper,
               Function<B, C> bcMapper) {

        ArrayList<A> difference = new ArrayList<>(collection);
        ArrayList<A> intersection = new ArrayList<>(collection);

        Set<C> bcs = set(otherCollection, bcMapper);

        for (A a : collection) {
            C ac = acMapper.apply(a);
            if (bcs.contains(ac)) {
                intersection.add(a);
            } else {
                difference.add(a);
            }
        }

        return new DifferenceResult<>(difference, intersection);
    }


    /**
     * 取差集
     *
     * @param collection      集合
     * @param otherCollection 另一个集合
     * @return 差集
     */
    @Deprecated
    public static <A, B> List<A> subtract(Collection<A> collection, Collection<B> otherCollection,
                                          Function<B, A> aMapper) {
        ArrayList<A> collectionList = new ArrayList<>(collection);
        for (B b : otherCollection) {
            collectionList.remove(aMapper.apply(b));
        }
        return collectionList;
    }


    /**
     * 从 collection 找到所有匹配项 <p>
     *
     * @param collection 集合
     * @param filter     过滤器
     * @return 所有匹配项
     */
    public static <A> List<A> filter(Collection<A> collection, Predicate<A> filter) {
        ArrayList<A> matchedItems = new ArrayList<>();
        for (A a : collection) {
            if (filter.test(a)) {
                matchedItems.add(a);
            }
        }
        return matchedItems;
    }

    /**
     * 从 collection 找到所有匹配项 <p>
     *
     * @param collection     集合
     * @param filter         过滤器
     * @param restCollection 其余项集合
     * @return 所有匹配项
     */
    public static <A> List<A> filter(Collection<A> collection, Predicate<A> filter,
                                     Collection<A> restCollection) {
        ArrayList<A> matchedItems = new ArrayList<>();
        for (A a : collection) {
            if (filter.test(a)) {
                matchedItems.add(a);
            } else {
                restCollection.add(a);
            }
        }
        return matchedItems;
    }

    /**
     * 统计
     *
     * @param collection 集合
     * @param filter     过滤器
     * @param <A>        集合类型
     * @return 数量
     */
    public static <A> int count(Collection<A> collection, Predicate<A> filter) {
        int count = 0;
        for (A a : collection) {
            if (filter.test(a)) {
                count++;
            }
        }
        return count;
    }

    /**
     * count distinct(field)
     *
     * @param collection 集合
     * @param fMapper    成员变量映射器
     * @param filter     过滤器
     * @param <A>        集合类型
     * @param <F>        成员类型
     * @return 数量
     */
    public static <A, F> int countDistinct(Collection<A> collection, Function<A, F> fMapper, Predicate<F> filter) {
        Set<F> fs = new HashSet<>();
        for (A a : collection) {
            F f = fMapper.apply(a);
            if (filter.test(f)) {
                fs.add(f);
            }
        }
        return fs.size();
    }


    /**
     * 从 map 中映射出匹配的 key set<p>
     *
     * @param map        map
     * @param bPredicate 判断器
     * @return 映射出的 set
     */
    public static <A, B> HashSet<A> mapKeysByValue(Map<A, B> map, Predicate<B> bPredicate) {
        HashSet<A> set = new HashSet<>();
        map.forEach((key, value) -> {
            if (bPredicate.test(value)) {
                set.add(key);
            }
        });
        return set;
    }

    /**
     * 遍历、累加
     *
     * @param as          集合
     * @param aPredicate  判断器。判断是否参与计算
     * @param identity    初始值
     * @param accumulator 累加器
     * @return 累加结果
     */
    public static <A, B> B reduce(Collection<A> as, Predicate<A> aPredicate, B identity,
                                  BiFunction<A, B, B> accumulator) {
        for (A a : as) {
            if (aPredicate.test(a)) {
                identity = accumulator.apply(a, identity);
            }
        }
        return identity;
    }


    /**
     * 遍历、累加
     *
     * @param as          集合
     * @param identity    初始值
     * @param accumulator 累加器
     * @return 累加结果
     */
    public static <A, B> B reduce(Collection<A> as, B identity, BiFunction<A, B, B> accumulator) {
        for (A a : as) {
            identity = accumulator.apply(a, identity);
        }
        return identity;
    }

    /**
     * 拼接集合为字符串
     *
     * @param collection 集合
     * @param separator  分隔符
     * @return 字符串
     */
    public static String join(Collection<?> collection, String separator) {
        boolean firstSet = false;
        StringBuilder sb = new StringBuilder();

        for (Object o : collection) {
            if (firstSet) {
                sb.append(separator);
            } else {
                firstSet = true;
            }
            sb.append(o);
        }
        return sb.toString();
    }

    /**
     * 根据字段去重
     *
     * @param as          集合
     * @param fieldGetter 字段获取器
     */
    public static <A, F> List<A> distinct(Collection<A> as, Function<A, F> fieldGetter) {
        Set<F> fs = new HashSet<>();
        ArrayList<A> distinctAs = new ArrayList<>();
        for (A a : as) {
            if (fs.add(fieldGetter.apply(a))) {
                distinctAs.add(a);
            }
        }
        return distinctAs;
    }

    /**
     * 根据比较器去重
     *
     * @param collection 集合
     * @param comparator 比较器
     */
    public static <A> List<A> distinctByComparator(Collection<A> collection, BiPredicate<A, A> comparator) {
        ArrayList<A> distinctCollection = new ArrayList<>();
        iterateAndFindMatch(collection, distinctCollection, comparator, (match, a) -> {
            if (!match) {
                distinctCollection.add(a);
            }
        });
        return distinctCollection;
    }

    /**
     * 对于每个 provider 中元素，找到在 base 中匹配的元素
     */
    private static <A> void iterateAndFindMatch(Collection<A> provider, Collection<A> base,
                                                BiPredicate<A, A> comparator,
                                                BiConsumer<Boolean, A> matchingConsumer) {
        for (A a : provider) {
            boolean match = false;
            for (A a1 : base) {
                if (comparator.test(a, a1)) {
                    match = true;
                    break;
                }
            }
            matchingConsumer.accept(match, a);
        }
    }

    /**
     * 找出任一个
     *
     * @param as        集合
     * @param predicate 判断器
     */
    public static <A> Optional<A> findAny(Collection<A> as, Predicate<A> predicate) {
        for (A a : as) {
            if (predicate.test(a)) {
                return Optional.of(a);
            }
        }
        return Optional.empty();
    }

    /**
     * 找出任一个，如果不存在则计算并添加
     *
     * @param as        集合
     * @param predicate 判断器
     */
    public static <A> A computeIfAbsent(Collection<A> as, Predicate<A> predicate, Supplier<A> supplier) {
        for (A a : as) {
            if (predicate.test(a)) {
                return a;
            }
        }
        A a = supplier.get();
        as.add(a);
        return a;
    }

    /**
     * 取出最大的字段
     *
     * @param as          集合
     * @param fieldGetter 字段获取器
     */
    public static <A, F extends Comparable<? super F>> F max(Collection<A> as, Function<A, F> fieldGetter) {
        return getLimit(as, fieldGetter, i -> i > 0);
    }

    /**
     * 取出最小的字段
     *
     * @param as          集合
     * @param fieldGetter 字段获取器
     */
    public static <A, F extends Comparable<? super F>> F min(Collection<A> as, Function<A, F> fieldGetter) {
        return getLimit(as, fieldGetter, i -> i < 0);
    }

    /**
     * 取出最极限的字段
     *
     * @param as          集合
     * @param fieldGetter 字段获取器
     */
    private static <A, F extends Comparable<? super F>> F getLimit(Collection<A> as, Function<A, F> fieldGetter,
                                                                   Predicate<Integer> resultTester) {
        F limit = null;
        for (A a : as) {
            F f = fieldGetter.apply(a);
            if (limit == null || (f != null && resultTester.test(f.compareTo(limit)))) {
                limit = f;
            }
        }
        return limit;
    }

    /**
     * 正序排序
     *
     * @param as          集合
     * @param fieldGetter 字段获取器
     */
    public static <A, F extends Comparable<? super F>> List<A> ascend(Collection<A> as, Function<A, F> fieldGetter) {
        ArrayList<A> sortedList = new ArrayList<>(as);
        sortedList.sort(Comparator.comparing(fieldGetter));
        return sortedList;
    }

    /**
     * 正序排序 Map
     *
     * @param map Map
     */
    public static <K, V, F extends Comparable<? super F>> LinkedHashMap<K, V>
    ascend(Map<K, V> map, BiFunction<K, V, F> aGetter) {
        LinkedHashMap<K, V> sortedMap = new LinkedHashMap<>();
        for (Map.Entry<K, V> ascendedEntry : ascend(map.entrySet(), e -> aGetter.apply(e.getKey(), e.getValue()))) {
            sortedMap.put(ascendedEntry.getKey(), ascendedEntry.getValue());
        }
        return sortedMap;
    }

    /**
     * 倒序排序
     *
     * @param as          集合
     * @param fieldGetter 字段获取器
     */
    public static <A, F extends Comparable<? super F>> List<A> descend(Collection<A> as, Function<A, F> fieldGetter) {
        ArrayList<A> sortedList = new ArrayList<>(as);
        sortedList.sort(Comparator.comparing(fieldGetter).reversed());
        return sortedList;
    }

    /**
     * 倒序排序 Map
     *
     * @param map Map
     */
    public static <K, V, F extends Comparable<? super F>> LinkedHashMap<K, V>
    descend(Map<K, V> map, BiFunction<K, V, F> aGetter) {
        LinkedHashMap<K, V> sortedMap = new LinkedHashMap<>();
        for (Map.Entry<K, V> ascendedEntry : descend(map.entrySet(), e -> aGetter.apply(e.getKey(), e.getValue()))) {
            sortedMap.put(ascendedEntry.getKey(), ascendedEntry.getValue());
        }
        return sortedMap;
    }

    public static boolean isEmpty(Collection<?> collection) {
        return null == collection || collection.isEmpty();
    }

    /**
     * 取差集的结果
     *
     * @param <A> 被取差集的类型
     */
    @Getter
    @ToString
    @AllArgsConstructor
    public static class DifferenceResult<A> {

        /**
         * 差集
         */
        private List<A> difference;

        /**
         * 交集
         */
        private List<A> intersection;
    }
}
