package com.dawnbook.xxd.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 文艺风格随机昵称生成工具类
 * 生成2-6个字的低重复率文艺昵称（扩充词汇库版）
 */
public class NicknameUtil {

    private NicknameUtil() {}

    // 前缀
    private static final String[] PREFIXES = {
            // 单字意象
            "清", "晚", "云", "风", "星", "月", "江", "山", "书", "墨",
            "知", "念", "寻", "遇", "安", "初", "南", "北", "秋", "夏",
            "温", "凉", "辞", "归", "屿", "森", "辰", "笙", "弦", "松",
            "竹", "梅", "兰", "菊", "柳", "荷", "泉", "溪", "海", "川",
            "晨", "暮", "朝", "夕", "霜", "雪", "雨", "露", "风", "雾",
            "烟", "霞", "虹", "雷", "电", "云", "波", "澜", "潮", "汐",
            "琴", "棋", "书", "画", "诗", "酒", "花", "茶", "剑", "马",
            // 双字意象
            "清欢", "晚风", "星河", "山川", "知意", "念安", "寻鹿", "遇溪",
            "听风", "观云", "望月", "踏雪", "寻梅", "折柳", "采莲", "听涛",
            "闻笛", "抚琴", "酌酒", "品茗", "观棋", "听雨", "沐风", "踏浪",
            "寻梦", "忆旧", "思归", "念远", "惜时", "忘忧", "寄情", "抒怀",
            "闲看", "漫随", "静待", "轻拥", "浅尝", "慢品", "微醺", "半醒"
    };

    // 主体部分
    private static final String[] CORE_WORDS = {
            // 单字核心
            "梦", "影", "尘", "歌", "酒", "茶", "舟", "帆", "桥", "岸",
            "光", "晨", "暮", "雪", "雨", "露", "霜", "灯", "影", "笺",
            "痕", "迹", "声", "香", "色", "味", "形", "态", "魂", "魄",
            "心", "意", "情", "思", "念", "想", "忆", "记", "忘", "悟",
            "行", "走", "停", "留", "去", "来", "聚", "散", "离", "合",
            "生", "死", "盛", "衰", "荣", "枯", "起", "落", "沉", "浮",
            // 双字核心
            "流年", "浮生", "故里", "长安", "江南", "人间", "山河", "晚风",
            "轻语", "浅唱", "微醺", "清酌", "闲庭", "疏影", "暗香", "惊鸿",
            "过客", "归人", "知己", "故交", "新知", "旧友", "相逢", "别离",
            "初见", "重逢", "缘起", "缘灭", "情深", "意重", "相思", "相忘",
            "安然", "自若", "淡然", "悠然", "坦然", "欣然", "怡然", "萧然",
            "倾城", "倾国", "倾心", "倾情", "倾慕", "倾心", "倾城", "倾世",
            "浮生", "若梦", "人生", "如戏", "岁月", "如歌", "时光", "似箭",
            "韶华", "白首", "青春", "迟暮", "红颜", "白发", "年少", "年老"
    };

    // 点缀
    private static final String[] SUFFIXES = {
            "", "客", "者", "生", "子", "卿", "兮", "之", "矣", "然",
            "也", "尔", "安", "遥", "悠", "宁", "静", "默", "尘", "烟",
            "云", "风", "月", "星", "雪", "霜", "雨", "露", "霞", "雾",
            "溪", "泉", "川", "海", "江", "河", "山", "岳", "峰", "岭",
            "亭", "台", "楼", "阁", "轩", "榭", "堂", "馆", "斋", "舍",
            "翁", "叟", "童", "妪", "郎", "娘", "君", "臣", "兵", "将",
            "僧", "道", "儒", "侠", "隐", "仙", "魔", "神", "鬼", "怪"
    };

    /**
     * 生成单个随机文艺昵称
     * @return 2-6个字的文艺昵称
     */
    public static String generateNickname() {
        Random random = ThreadLocalRandom.current();

        // 随机决定昵称长度（2-6字）
        int targetLength = random.nextInt(5) + 2;

        StringBuilder nickname = new StringBuilder();

        // 第一步：随机选择前缀（保证至少选1个字符）
        String prefix = PREFIXES[random.nextInt(PREFIXES.length)];
        nickname.append(prefix);

        // 第二步：补充核心词，直到接近目标长度
        while (nickname.length() < targetLength - 1) { // 留1个位置给后缀
            String core = CORE_WORDS[random.nextInt(CORE_WORDS.length)];
            // 避免拼接后超过目标长度
            if (nickname.length() + core.length() <= targetLength - 1) {
                nickname.append(core);
            } else {
                // 截取核心词的部分字符
                int takeLength = targetLength - 1 - nickname.length();
                nickname.append(core, 0, takeLength);
            }
        }

        // 第三步：添加后缀（可能为空），保证最终长度符合要求
        String suffix = SUFFIXES[random.nextInt(SUFFIXES.length)];
        if (nickname.length() + suffix.length() <= targetLength) {
            nickname.append(suffix);
        }

        // 最终长度校验，确保在2-6字之间
        if (nickname.length() < 2) {
            nickname.append(CORE_WORDS[random.nextInt(CORE_WORDS.length)], 0, 2 - nickname.length());
        } else if (nickname.length() > 6) {
            nickname = new StringBuilder(nickname.substring(0, 6));
        }

        return nickname.toString();
    }

    /**
     * 批量生成昵称（去重）
     * @param count 生成数量
     * @return 去重后的昵称列表
     */
    public static List<String> generateNicknames(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("生成数量必须大于0");
        }

        List<String> nicknames = new ArrayList<>();
        while (nicknames.size() < count) {
            String nickname = generateNickname();
            if (!nicknames.contains(nickname)) {
                nicknames.add(nickname);
            }
        }

        return nicknames;
    }

    // 测试方法
    public static void main(String[] args) {
        // 生成单个昵称
        System.out.println("单个昵称示例：");
        System.out.println(generateNickname());

        // 批量生成15个昵称
        System.out.println("\n批量生成15个昵称：");
        List<String> nicknames = generateNicknames(15);
        for (int i = 0; i < nicknames.size(); i++) {
            System.out.println((i + 1) + ". " + nicknames.get(i));
        }
    }
}