package com.playcity.notice;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Translates the canonical English operator text into additional locales. */
final class NoticeSecondaryLocalizer {
    private static final Localized FALLBACK = localized(
            "无法完成请求的操作。请检查服务器控制台。",
            "要求された操作を完了できませんでした。サーバーコンソールを確認してください。",
            "L’opération demandée n’a pas pu être effectuée. Consultez la console du serveur."
    );

    private static final Map<String, Localized> EXACT = Map.ofEntries(
            entry("The requested operation could not be completed. Check the server console.", FALLBACK),
            entry("Reloading configuration and storage...", "正在重新加载配置和存储...", "設定とストレージを再読み込みしています...", "Rechargement de la configuration et du stockage…"),
            entry("Configuration reloaded.", "配置已重新加载。", "設定を再読み込みしました。", "Configuration rechargée."),
            entry("Automatic notices started.", "自动公告已启动。", "自動通知を開始しました。", "Diffusion automatique démarrée."),
            entry("Automatic notices stopped.", "自动公告已停止。", "自動通知を停止しました。", "Diffusion automatique arrêtée."),
            entry("random", "随机", "ランダム", "aléatoire"),
            entry("sequential", "顺序", "順番", "séquentiel"),
            entry("enabled", "已启用", "有効", "activé"),
            entry("disabled", "已禁用", "無効", "désactivé"),
            entry("ready", "就绪", "準備完了", "prêt"),
            entry("not ready", "未就绪", "準備未完了", "non prêt"),
            entry("loading", "正在加载", "読み込み中", "chargement"),
            entry("error", "错误", "エラー", "erreur"),
            entry("closed", "已关闭", "終了", "fermé"),
            entry("Recovery: check the server console, fix config.yml, then run /notice reload", "恢复：检查服务器控制台，修正 config.yml，然后运行 /notice reload", "復旧：サーバーコンソールを確認して config.yml を修正し、/notice reload を実行してください", "Récupération : consultez la console, corrigez config.yml, puis exécutez /notice reload"),
            entry("Storage is loading. Check again when loading is complete.", "存储正在加载。请在加载完成后重试。", "ストレージを読み込み中です。完了後にもう一度確認してください。", "Le stockage est en cours de chargement. Réessayez une fois le chargement terminé."),
            entry("Start: /notice start", "启动：/notice start", "開始：/notice start", "Démarrer : /notice start"),
            entry("Add the first notice: /notice add <message>", "添加第一条公告：/notice add <消息>", "最初の通知を追加：/notice add <メッセージ>", "Ajouter la première annonce : /notice add <message>"),
            entry("No notices are registered.", "尚未注册任何公告。", "登録されている通知はありません。", "Aucune annonce n’est enregistrée."),
            entry("The page must be an integer of 1 or greater.", "页码必须是大于或等于 1 的整数。", "ページは1以上の整数で指定してください。", "La page doit être un entier supérieur ou égal à 1."),
            entry("The number must be an integer of 1 or greater.", "编号必须是大于或等于 1 的整数。", "番号は1以上の整数で指定してください。", "Le numéro doit être un entier supérieur ou égal à 1."),
            entry("Enter a prefix, or use clear to remove it.", "请输入前缀，或使用 clear 将其删除。", "prefix を入力するか、削除する場合は clear を使用してください。", "Saisissez un préfixe, ou utilisez clear pour le supprimer."),
            entry("There are no notices to delete.", "没有可删除的公告。", "削除できる通知はありません。", "Aucune annonce à supprimer."),
            entry("This command is available only when storage.method=mariadb.", "此命令仅在 storage.method=mariadb 时可用。", "このコマンドは storage.method=mariadb の場合のみ使用できます。", "Cette commande est disponible uniquement avec storage.method=mariadb."),
            entry("This command is available only with a database storage method.", "此命令仅在使用数据库存储方式时可用。", "このコマンドはDBストレージ使用時のみ利用できます。", "Cette commande est disponible uniquement avec un stockage en base de données."),
            entry("The MariaDB storage is not ready.", "MariaDB 存储尚未就绪。", "MariaDB ストレージの準備ができていません。", "Le stockage MariaDB n’est pas prêt."),
            entry("The database storage is not ready.", "数据库存储尚未就绪。", "DBストレージの準備ができていません。", "Le stockage en base de données n’est pas prêt."),
            entry("MariaDB settings are missing.", "缺少 MariaDB 设置。", "MariaDB の設定がありません。", "La configuration MariaDB est absente."),
            entry("PostgreSQL settings are missing.", "缺少 PostgreSQL 设置。", "PostgreSQL の設定がありません。", "La configuration PostgreSQL est absente."),
            entry("messages must be a list of strings.", "messages 必须是字符串列表。", "messages は文字列のリストである必要があります。", "messages doit être une liste de chaînes."),
            entry("If config.yml contains no notices, the database will not be changed.", "如果 config.yml 中没有公告，数据库将不会被更改。", "config.yml に通知がない場合、データベースは変更されません。", "Si config.yml ne contient aucune annonce, la base de données ne sera pas modifiée."),
            entry("There are no notices to migrate from config.yml.", "config.yml 中没有可迁移的公告。", "config.yml に移行できる通知がありません。", "Aucune annonce de config.yml à migrer."),
            entry("MariaDB synchronization is already running. Check /notice status.", "MariaDB 同步已在进行中。请查看 /notice status。", "MariaDB の同期はすでに実行中です。/notice status を確認してください。", "La synchronisation MariaDB est déjà en cours. Consultez /notice status."),
            entry("Database synchronization is already running. Check /notice status.", "数据库同步已在进行中。请查看 /notice status。", "DB同期はすでに実行中です。/notice status を確認してください。", "La synchronisation de la base est déjà en cours. Consultez /notice status."),
            entry("Starting MariaDB synchronization...", "正在启动 MariaDB 同步...", "MariaDB の同期を開始しています...", "Démarrage de la synchronisation MariaDB…"),
            entry("Starting database synchronization...", "正在启动数据库同步...", "DB同期を開始しています...", "Démarrage de la synchronisation de la base…"),
            entry("Adding the notice to MariaDB...", "正在将公告添加到 MariaDB...", "通知を MariaDB に追加しています...", "Ajout de l’annonce à MariaDB…"),
            entry("Adding the notice to the database...", "正在将公告添加到数据库...", "通知をDBに追加しています...", "Ajout de l’annonce à la base…"),
            entry("Deleting all notices from MariaDB...", "正在从 MariaDB 删除所有公告...", "MariaDB からすべての通知を削除しています...", "Suppression de toutes les annonces de MariaDB…"),
            entry("Deleting all notices from the database...", "正在从数据库删除所有公告...", "DBからすべての通知を削除しています...", "Suppression de toutes les annonces de la base…"),
            entry("Replacing MariaDB notices with notices from config.yml...", "正在使用 config.yml 中的公告替换 MariaDB 公告...", "MariaDB の通知を config.yml の通知で置き換えています...", "Remplacement des annonces MariaDB par celles de config.yml…"),
            entry("Replacing database notices with notices from config.yml...", "正在使用 config.yml 中的公告替换数据库公告...", "DBの通知をconfig.ymlの通知で置き換えています...", "Remplacement des annonces de la base par celles de config.yml…"),
            entry("Adding notices from config.yml to MariaDB...", "正在将 config.yml 中的公告添加到 MariaDB...", "config.yml の通知を MariaDB に追加しています...", "Ajout des annonces de config.yml à MariaDB…"),
            entry("Adding notices from config.yml to the database...", "正在将 config.yml 中的公告添加到数据库...", "config.ymlの通知をDBに追加しています...", "Ajout des annonces de config.yml à la base…"),
            entry("Saving the shared prefix to MariaDB...", "正在将共享前缀保存到 MariaDB...", "共通 prefix を MariaDB に保存しています...", "Enregistrement du préfixe commun dans MariaDB…"),
            entry("Saving the shared prefix to the database...", "正在将共享前缀保存到数据库...", "共通prefixをDBに保存しています...", "Enregistrement du préfixe commun dans la base…"),
            entry("Saving the broadcast interval to MariaDB...", "正在将广播间隔保存到 MariaDB...", "配信間隔を MariaDB に保存しています...", "Enregistrement de l’intervalle de diffusion dans MariaDB…"),
            entry("Saving the broadcast interval to the database...", "正在将广播间隔保存到数据库...", "配信間隔をDBに保存しています...", "Enregistrement de l’intervalle de diffusion dans la base…"),
            entry("Saving the database synchronization interval to MariaDB...", "正在将数据库同步间隔保存到 MariaDB...", "DB 同期間隔を MariaDB に保存しています...", "Enregistrement de l’intervalle de synchronisation dans MariaDB…"),
            entry("Saving the database synchronization interval to the database...", "正在将数据库同步间隔保存到数据库...", "DB同期間隔をDBに保存しています...", "Enregistrement de l’intervalle de synchronisation dans la base…"),
            entry("The notice was broadcast immediately.", "公告已立即广播。", "通知をすぐに配信しました。", "L’annonce a été diffusée immédiatement."),
            entry("The prefix was changed.", "前缀已更改。", "prefix を変更しました。", "Le préfixe a été modifié."),
            entry("Seconds must be an integer of 1 or greater.", "秒数必须是大于或等于 1 的整数。", "秒数は1以上の整数で指定してください。", "Le nombre de secondes doit être un entier supérieur ou égal à 1."),
            entry("Minutes must be a non-negative integer.", "分钟数必须是非负整数。", "分数は0以上の整数で指定してください。", "Le nombre de minutes doit être un entier positif ou nul."),
            entry("Enter true or false.", "请输入 true 或 false。", "true または false を入力してください。", "Saisissez true ou false."),
            entry("Notice administration help", "Notice 管理帮助", "Notice 管理ヘルプ", "Aide d’administration de Notice"),
            entry("waiting (storage is loading)", "等待中（正在加载存储）", "待機中（ストレージを読み込み中）", "en attente (chargement du stockage)"),
            entry("waiting (no notices registered)", "等待中（未注册公告）", "待機中（通知未登録）", "en attente (aucune annonce enregistrée)"),
            entry("running", "运行中", "実行中", "en cours"),
            entry("waiting (starts when a player joins)", "等待中（玩家加入后启动）", "待機中（プレイヤー参加時に開始）", "en attente (démarre à la connexion d’un joueur)"),
            entry("stopped (check the database connection)", "已停止（请检查数据库连接）", "停止中（DB 接続を確認してください）", "arrêté (vérifiez la connexion à la base)"),
            entry("synchronizing now", "正在同步", "同期中", "synchronisation en cours"),
            entry("automatic synchronization disabled", "自动同步已禁用", "自動同期は無効", "synchronisation automatique désactivée"),
            entry("Storage is loading. Check /notice status shortly.", "存储正在加载。请稍后查看 /notice status。", "ストレージを読み込み中です。しばらくしてから /notice status を確認してください。", "Le stockage est en cours de chargement. Consultez /notice status dans un instant."),
            entry("Next: check /notice status, fix the database settings, then run /notice reload", "下一步：查看 /notice status，修正数据库设置，然后运行 /notice reload", "次の手順：/notice status を確認し、DB 設定を修正して /notice reload を実行", "Étape suivante : consultez /notice status, corrigez la base, puis exécutez /notice reload"),
            entry("configuration reload", "重新加载配置", "設定の再読み込み", "rechargement de la configuration"),
            entry("starting automatic notices", "启动自动公告", "自動通知の開始", "démarrage des annonces automatiques"),
            entry("stopping automatic notices", "停止自动公告", "自動通知の停止", "arrêt des annonces automatiques"),
            entry("adding a notice", "添加公告", "通知の追加", "ajout d’une annonce"),
            entry("editing a notice", "编辑公告", "通知の編集", "modification d’une annonce"),
            entry("changing a message prefix", "更改消息前缀", "メッセージ prefix の変更", "modification du préfixe d’un message"),
            entry("deleting a notice", "删除公告", "通知の削除", "suppression d’une annonce"),
            entry("deleting all notices", "删除所有公告", "通知の全削除", "suppression de toutes les annonces"),
            entry("migrating notices", "迁移公告", "通知の移行", "migration des annonces"),
            entry("MariaDB synchronization", "MariaDB 同步", "MariaDB 同期", "synchronisation MariaDB"),
            entry("database synchronization", "数据库同步", "DB同期", "synchronisation de la base"),
            entry("immediate notice broadcast", "立即广播公告", "通知の即時配信", "diffusion immédiate d’une annonce"),
            entry("prefix change", "更改前缀", "prefix の変更", "modification du préfixe"),
            entry("interval change", "更改间隔", "interval の変更", "modification de l’intervalle"),
            entry("database synchronization interval change", "更改数据库同步间隔", "DB 同期間隔の変更", "modification de l’intervalle de synchronisation"),
            entry("shuffle change", "更改随机模式", "shuffle の変更", "modification du mode aléatoire"),
            entry("console output change", "更改控制台输出", "コンソール出力の変更", "modification de la sortie console"),
            entry("language change", "更改语言", "言語の変更", "modification de la langue"),
            entry("Wait for the current MariaDB operation to finish, then try again.", "请等待当前 MariaDB 操作完成后重试。", "現在の MariaDB 処理が完了してから再試行してください。", "Attendez la fin de l’opération MariaDB en cours, puis réessayez."),
            entry("Wait for the current database operation to finish, then try again.", "请等待当前数据库操作完成后重试。", "現在のDB処理が完了してから再試行してください。", "Attendez la fin de l’opération de base en cours, puis réessayez."),
            entry("Per-notice prefixes are not supported in YAML mode.", "YAML 模式不支持每条公告单独设置前缀。", "YAML モードでは通知ごとの prefix は使用できません。", "Les préfixes par annonce ne sont pas disponibles en mode YAML."),
            entry("Database synchronization is already running.", "数据库同步已在进行中。", "データベース同期はすでに実行中です。", "La synchronisation de la base est déjà en cours."),
            entry("The database synchronization result was discarded because the configuration changed.", "由于配置已更改，数据库同步结果未被应用。", "設定が変更されたため、DB 同期結果は適用されませんでした。", "Le résultat de synchronisation a été ignoré car la configuration a changé."),
            entry("The notice list is empty.", "公告列表为空。", "通知リストが空です。", "La liste des annonces est vide."),
            entry("The YAML storage is not ready.", "YAML 存储尚未就绪。", "YAML ストレージの準備ができていません。", "Le stockage YAML n’est pas prêt."),
            entry("The result was discarded because the storage configuration changed.", "由于存储配置已更改，结果未被应用。", "ストレージ設定が変更されたため、結果は適用されませんでした。", "Le résultat a été ignoré car la configuration du stockage a changé."),
            entry("The notice count cannot be negative.", "公告数量不能为负数。", "通知数を負の値にはできません。", "Le nombre d’annonces ne peut pas être négatif."),
            entry("The message and settings tables must have different names.", "消息表和设置表必须使用不同的名称。", "メッセージテーブルと設定テーブルには別の名前が必要です。", "Les tables de messages et de paramètres doivent avoir des noms différents."),
            entry("IPv6 addresses must be enclosed in brackets.", "IPv6 地址必须用方括号括起来。", "IPv6 アドレスは角括弧で囲んでください。", "Les adresses IPv6 doivent être placées entre crochets."),
            entry("Failed to load the Notice configuration.", "无法加载 Notice 配置。", "Notice の設定を読み込めませんでした。", "Impossible de charger la configuration de Notice."),
            entry("Periodic MariaDB synchronization failed.", "定期 MariaDB 同步失败。", "MariaDB の定期同期に失敗しました。", "Échec de la synchronisation périodique MariaDB."),
            entry("Periodic database synchronization failed.", "定期数据库同步失败。", "DBの定期同期に失敗しました。", "Échec de la synchronisation périodique de la base.")
    );

    private static final List<TranslationRule> RULES = List.of(
            rule("^You do not have permission\\. \\((.+)\\)$", "您没有权限。($1)", "権限がありません。($1)", "Vous n’avez pas la permission. ($1)"),
            rule("^Unknown command: (.+)$", "未知命令：$1", "不明なコマンドです：$1", "Commande inconnue : $1"),
            rule("^Wait for (\\d+) MariaDB operation\\(s\\) to finish, then run /notice reload again\\.$", "请等待 $1 个 MariaDB 操作完成，然后再次运行 /notice reload。", "$1 件の MariaDB 処理が完了してから /notice reload を再実行してください。", "Attendez la fin de $1 opération(s) MariaDB, puis relancez /notice reload."),
            rule("^Wait for (\\d+) database operation\\(s\\) to finish, then run /notice reload again\\.$", "请等待 $1 个数据库操作完成，然后再次运行 /notice reload。", "$1件のDB処理が完了してから /notice reload を再実行してください。", "Attendez la fin de $1 opération(s) de base, puis relancez /notice reload."),
            rule("^Notice (.+) status$", "Notice $1 状态", "Notice $1 ステータス", "État de Notice $1"),
            nested("^Automatic broadcast: (.+)$", "自动广播：", "自動配信：", "Diffusion automatique : "),
            nested("^Storage: (.+)$", "存储：", "ストレージ：", "Stockage : "),
            rule("^Notices: (\\d+) · every (\\d+) seconds · (.+)$", matcher -> localized(
                    "公告：" + matcher.group(1) + " 条 · 每 " + matcher.group(2) + " 秒 · " + translate(NoticeLanguage.CHINESE_SIMPLIFIED, matcher.group(3)),
                    "通知：" + matcher.group(1) + "件 · " + matcher.group(2) + "秒ごと · " + translate(NoticeLanguage.JAPANESE, matcher.group(3)),
                    "Annonces : " + matcher.group(1) + " · toutes les " + matcher.group(2) + " secondes · " + translate(NoticeLanguage.FRENCH, matcher.group(3))
            )),
            nested("^Console output: (.+)$", "控制台输出：", "コンソール出力：", "Sortie console : "),
            nested("^Database connection: (.+)$", "数据库连接：", "DB 接続：", "Connexion à la base : "),
            nested("^Database synchronization: (.+)$", "数据库同步：", "DB 同期：", "Synchronisation de la base : "),
            rule("^(\\d+) database operation\\(s\\) running or queued$", "$1 个数据库操作正在运行或排队", "$1件のDB処理を実行中または待機中", "$1 opération(s) de base en cours ou en attente"),
            rule("^Language: (.+)$", "语言：$1", "言語：$1", "Langue : $1"),
            rule("^Usage: /(.+) list \\[page]$", "用法：/$1 list [页码]", "使用法：/$1 list [ページ]", "Utilisation : /$1 list [page]"),
            rule("^Add: /(.+) add <message>$", "添加：/$1 add <消息>", "追加：/$1 add <メッセージ>", "Ajouter : /$1 add <message>"),
            rule("^Page range: 1-(\\d+)$", "页码范围：1-$1", "ページ範囲：1-$1", "Plage de pages : 1-$1"),
            rule("^Notice list (\\d+)/(\\d+) \\((\\d+) total\\)$", "公告列表 $1/$2（共 $3 条）", "通知一覧 $1/$2（全 $3 件）", "Liste des annonces $1/$2 ($3 au total)"),
            rule("^Other pages: /(.+) list <1-(\\d+)>$", "其他页：/$1 list <1-$2>", "別のページ：/$1 list <1-$2>", "Autres pages : /$1 list <1-$2>"),
            rule("^Usage: /(.+) add <message\\.\\.\\.>$", "用法：/$1 add <消息...>", "使用法：/$1 add <メッセージ...>", "Utilisation : /$1 add <message...>"),
            rule("^Notice added \\((\\d+) total\\)\\.$", "公告已添加（共 $1 条）。", "通知を追加しました（全 $1 件）。", "Annonce ajoutée ($1 au total)."),
            rule("^Usage: /(.+) set <number> <message\\.\\.\\.>$", "用法：/$1 set <编号> <消息...>", "使用法：/$1 set <番号> <メッセージ...>", "Utilisation : /$1 set <numéro> <message...>"),
            rule("^Notice (\\d+) was updated\\.$", "公告 $1 已更新。", "通知 $1 を更新しました。", "L’annonce $1 a été mise à jour."),
            rule("^Updating notice (\\d+) in MariaDB\\.\\.\\.$", "正在 MariaDB 中更新公告 $1...", "MariaDB で通知 $1 を更新しています...", "Mise à jour de l’annonce $1 dans MariaDB…"),
            rule("^Updating notice (\\d+) in the database\\.\\.\\.$", "正在数据库中更新公告 $1...", "DBで通知 $1 を更新しています...", "Mise à jour de l’annonce $1 dans la base…"),
            rule("^Usage: /(.+) msgprefix <number> <prefix\\.\\.\\.\\|clear>$", "用法：/$1 msgprefix <编号> <前缀...|clear>", "使用法：/$1 msgprefix <番号> <prefix...|clear>", "Utilisation : /$1 msgprefix <numéro> <préfixe...|clear>"),
            rule("^The prefix for notice (\\d+) was changed\\.$", "公告 $1 的前缀已更改。", "通知 $1 の prefix を変更しました。", "Le préfixe de l’annonce $1 a été modifié."),
            rule("^Saving the prefix for notice (\\d+) to MariaDB\\.\\.\\.$", "正在将公告 $1 的前缀保存到 MariaDB...", "通知 $1 の prefix を MariaDB に保存しています...", "Enregistrement du préfixe de l’annonce $1 dans MariaDB…"),
            rule("^Saving the prefix for notice (\\d+) to the database\\.\\.\\.$", "正在将公告 $1 的前缀保存到数据库...", "通知 $1 のprefixをDBに保存しています...", "Enregistrement du préfixe de l’annonce $1 dans la base…"),
            rule("^Usage: /(.+) remove <number>$", "用法：/$1 remove <编号>", "使用法：/$1 remove <番号>", "Utilisation : /$1 remove <numéro>"),
            rule("^Notice (\\d+) was deleted: (.*)$", "公告 $1 已删除：$2", "通知 $1 を削除しました：$2", "L’annonce $1 a été supprimée : $2"),
            rule("^Deleting notice (\\d+) from MariaDB\\.\\.\\.$", "正在从 MariaDB 删除公告 $1...", "MariaDB から通知 $1 を削除しています...", "Suppression de l’annonce $1 de MariaDB…"),
            rule("^Deleting notice (\\d+) from the database\\.\\.\\.$", "正在从数据库删除公告 $1...", "DBから通知 $1 を削除しています...", "Suppression de l’annonce $1 de la base…"),
            rule("^Usage: /(.+) clear \\[confirm]$", "用法：/$1 clear [confirm]", "使用法：/$1 clear [confirm]", "Utilisation : /$1 clear [confirm]"),
            rule("^All (\\d+) notices will be deleted\\. This action cannot be undone\\.$", "将删除全部 $1 条公告。此操作无法撤销。", "$1件の通知をすべて削除します。この操作は元に戻せません。", "Les $1 annonces seront supprimées. Cette action est irréversible."),
            rule("^Continue with /(.+) clear confirm$", "运行 /$1 clear confirm 以继续", "続行するには /$1 clear confirm", "Continuez avec /$1 clear confirm"),
            rule("^Deleted (\\d+) notice\\(s\\)\\.$", "已删除 $1 条公告。", "$1件の通知を削除しました。", "$1 annonce(s) supprimée(s)."),
            rule("^Usage: /(.+) migrate \\[replace \\[confirm]]$", "用法：/$1 migrate [replace [confirm]]", "使用法：/$1 migrate [replace [confirm]]", "Utilisation : /$1 migrate [replace [confirm]]"),
            rule("^Usage: /(.+) migrate replace \\[confirm]$", "用法：/$1 migrate replace [confirm]", "使用法：/$1 migrate replace [confirm]", "Utilisation : /$1 migrate replace [confirm]"),
            rule("^The (\\d+) current MariaDB notice\\(s\\) will be replaced with notices from config\\.yml\\.$", "当前 $1 条 MariaDB 公告将被 config.yml 中的公告替换。", "現在の MariaDB 通知 $1件を config.yml の通知で置き換えます。", "Les $1 annonce(s) MariaDB seront remplacées par celles de config.yml."),
            rule("^The (\\d+) current database notice\\(s\\) will be replaced with notices from config\\.yml\\.$", "当前 $1 条数据库公告将被 config.yml 中的公告替换。", "現在のDB通知 $1件をconfig.ymlの通知で置き換えます。", "Les $1 annonce(s) de la base seront remplacées par celles de config.yml."),
            rule("^Continue with /(.+) migrate replace confirm$", "运行 /$1 migrate replace confirm 以继续", "続行するには /$1 migrate replace confirm", "Continuez avec /$1 migrate replace confirm"),
            rule("^MariaDB notices were replaced with (\\d+) notice\\(s\\)\\.$", "MariaDB 公告已替换为 $1 条公告。", "MariaDB の通知を $1件に置き換えました。", "Les annonces MariaDB ont été remplacées par $1 annonce(s)."),
            rule("^Database notices were replaced with (\\d+) notice\\(s\\)\\.$", "数据库公告已替换为 $1 条公告。", "DBの通知を $1件に置き換えました。", "Les annonces de la base ont été remplacées par $1 annonce(s)."),
            rule("^Added (\\d+) notice\\(s\\) to MariaDB\\.$", "已向 MariaDB 添加 $1 条公告。", "MariaDB に $1件の通知を追加しました。", "$1 annonce(s) ajoutée(s) à MariaDB."),
            rule("^Added (\\d+) notice\\(s\\) to the database\\.$", "已向数据库添加 $1 条公告。", "DBに $1件の通知を追加しました。", "$1 annonce(s) ajoutée(s) à la base."),
            rule("^MariaDB synchronization completed \\((\\d+) total\\)\\.$", "MariaDB 同步完成（共 $1 条）。", "MariaDB の同期が完了しました（全 $1 件）。", "Synchronisation MariaDB terminée ($1 au total)."),
            rule("^Database synchronization completed \\((\\d+) total\\)\\.$", "数据库同步完成（共 $1 条）。", "DB同期が完了しました（全 $1 件）。", "Synchronisation de la base terminée ($1 au total)."),
            rule("^Usage: /(.+) send <message\\.\\.\\.>$", "用法：/$1 send <消息...>", "使用法：/$1 send <メッセージ...>", "Utilisation : /$1 send <message...>"),
            rule("^Current prefix: (.*)$", "当前前缀：$1", "現在の prefix：$1", "Préfixe actuel : $1"),
            rule("^Usage: /(.+) prefix <prefix\\.\\.\\.>$", "用法：/$1 prefix <前缀...>", "使用法：/$1 prefix <prefix...>", "Utilisation : /$1 prefix <préfixe...>"),
            rule("^Current interval: (\\d+) seconds$", "当前间隔：$1 秒", "現在の interval：$1秒", "Intervalle actuel : $1 secondes"),
            rule("^Usage: /(.+) interval <seconds>$", "用法：/$1 interval <秒>", "使用法：/$1 interval <秒>", "Utilisation : /$1 interval <secondes>"),
            rule("^The interval was changed to (\\d+) seconds\\.$", "间隔已更改为 $1 秒。", "interval を $1秒に変更しました。", "L’intervalle a été fixé à $1 secondes."),
            rule("^Current database synchronization interval: (\\d+) minutes$", "当前数据库同步间隔：$1 分钟", "現在のDB同期間隔：$1分", "Intervalle actuel de synchronisation : $1 minutes"),
            rule("^Usage: /(.+) syncinterval <minutes> \\(0=disabled\\)$", "用法：/$1 syncinterval <分钟>（0=禁用）", "使用法：/$1 syncinterval <分>（0=無効）", "Utilisation : /$1 syncinterval <minutes> (0=désactivé)"),
            rule("^The database synchronization interval was changed to (\\d+) minutes\\.$", "数据库同步间隔已更改为 $1 分钟。", "DB 同期間隔を $1分に変更しました。", "L’intervalle de synchronisation a été fixé à $1 minutes."),
            rule("^Current (shuffle|console): (true|false)$", "当前 $1：$2", "現在の $1：$2", "$1 actuel : $2"),
            rule("^Usage: /(.+) (shuffle|console) <true\\|false>$", "用法：/$1 $2 <true|false>", "使用法：/$1 $2 <true|false>", "Utilisation : /$1 $2 <true|false>"),
            rule("^(shuffle|console) was changed to (true|false)\\.$", "$1 已更改为 $2。", "$1 を $2 に変更しました。", "$1 a été défini sur $2."),
            rule("^Saving the (random broadcast|console output) setting to MariaDB\\.\\.\\.$", matcher -> localized(
                    "正在将" + (matcher.group(1).startsWith("random") ? "随机广播" : "控制台输出") + "设置保存到 MariaDB...",
                    (matcher.group(1).startsWith("random") ? "ランダム配信" : "コンソール出力") + "設定を MariaDB に保存しています...",
                    "Enregistrement du paramètre de " + (matcher.group(1).startsWith("random") ? "diffusion aléatoire" : "sortie console") + " dans MariaDB…"
            )),
            rule("^Saving the (random broadcast|console output) setting to the database\\.\\.\\.$", matcher -> localized(
                    "正在将" + (matcher.group(1).startsWith("random") ? "随机广播" : "控制台输出") + "设置保存到数据库...",
                    (matcher.group(1).startsWith("random") ? "ランダム配信" : "コンソール出力") + "設定をDBに保存しています...",
                    "Enregistrement du paramètre de " + (matcher.group(1).startsWith("random") ? "diffusion aléatoire" : "sortie console") + " dans la base…"
            )),
            rule("^Status/control: /(.+) status \\| start \\| stop \\| reload$", "状态/控制：/$1 status | start | stop | reload", "状態/操作：/$1 status | start | stop | reload", "État/contrôle : /$1 status | start | stop | reload"),
            rule("^List: /(.+) list \\[page]$", "列表：/$1 list [页码]", "一覧：/$1 list [ページ]", "Liste : /$1 list [page]"),
            rule("^Edit: /(.+) add <message> \\| set <number> <message> \\| remove <number>$", "编辑：/$1 add <消息> | set <编号> <消息> | remove <编号>", "編集：/$1 add <メッセージ> | set <番号> <メッセージ> | remove <番号>", "Modifier : /$1 add <message> | set <numéro> <message> | remove <numéro>"),
            rule("^Delete all: /(.+) clear \\(confirmation required\\)$", "全部删除：/$1 clear（需要确认）", "全削除：/$1 clear（確認が必要）", "Tout supprimer : /$1 clear (confirmation requise)"),
            rule("^Broadcast now: /(.+) send <message>$", "立即广播：/$1 send <消息>", "即時配信：/$1 send <メッセージ>", "Diffuser maintenant : /$1 send <message>"),
            rule("^Display: /(.+) prefix <value> \\| msgprefix <number> <value\\|clear>$", "显示：/$1 prefix <值> | msgprefix <编号> <值|clear>", "表示：/$1 prefix <値> | msgprefix <番号> <値|clear>", "Affichage : /$1 prefix <valeur> | msgprefix <numéro> <valeur|clear>"),
            rule("^Timing/mode: /(.+) interval <seconds> \\| shuffle <true\\|false>$", "间隔/模式：/$1 interval <秒> | shuffle <true|false>", "間隔/方式：/$1 interval <秒> | shuffle <true|false>", "Intervalle/mode : /$1 interval <secondes> | shuffle <true|false>"),
            rule("^MariaDB: /(.+) sync \\| syncinterval <minutes> \\| migrate \\[replace]$", "MariaDB：/$1 sync | syncinterval <分钟> | migrate [replace]", "MariaDB：/$1 sync | syncinterval <分> | migrate [replace]", "MariaDB : /$1 sync | syncinterval <minutes> | migrate [replace]"),
            rule("^Database: /(.+) sync \\| syncinterval <minutes> \\| migrate \\[replace]$", "数据库：/$1 sync | syncinterval <分钟> | migrate [replace]", "DB：/$1 sync | syncinterval <分> | migrate [replace]", "Base de données : /$1 sync | syncinterval <minutes> | migrate [replace]"),
            rule("^Console output: /(.+) console <true\\|false>$", "控制台输出：/$1 console <true|false>", "コンソール出力：/$1 console <true|false>", "Sortie console : /$1 console <true|false>"),
            rule("^Language: /(.+) language <ko\\|en\\|zh-cn\\|ja\\|fr>$", "语言：/$1 language <ko|en|zh-cn|ja|fr>", "言語：/$1 language <ko|en|zh-cn|ja|fr>", "Langue : /$1 language <ko|en|zh-cn|ja|fr>"),
            rule("^Language changed to (ko|en|zh-cn|ja|fr)\\.$", "语言已更改为 $1。", "言語を $1 に変更しました。", "Langue définie sur $1."),
            rule("^(YAML|MariaDB|PostgreSQL) · (.+)$", matcher -> localized(
                    matcher.group(1) + " · " + translate(NoticeLanguage.CHINESE_SIMPLIFIED, matcher.group(2)),
                    matcher.group(1) + " · " + translate(NoticeLanguage.JAPANESE, matcher.group(2)),
                    matcher.group(1) + " · " + translate(NoticeLanguage.FRENCH, matcher.group(2))
            )),
            rule("^every (\\d+) minutes$", "每 $1 分钟", "$1分ごと", "toutes les $1 minutes"),
            rule("^(.+) failed\\. Check the server console\\.$", matcher -> localized(
                    translate(NoticeLanguage.CHINESE_SIMPLIFIED, matcher.group(1)) + "失败。请检查服务器控制台。",
                    translate(NoticeLanguage.JAPANESE, matcher.group(1)) + "に失敗しました。サーバーコンソールを確認してください。",
                    "Échec de " + translate(NoticeLanguage.FRENCH, matcher.group(1)) + ". Consultez la console du serveur."
            )),
            rule("^(.+) failed\\.$", matcher -> localized(
                    translate(NoticeLanguage.CHINESE_SIMPLIFIED, matcher.group(1)) + "失败。",
                    translate(NoticeLanguage.JAPANESE, matcher.group(1)) + "に失敗しました。",
                    "Échec de " + translate(NoticeLanguage.FRENCH, matcher.group(1)) + "."
            )),
            rule("^The notice message cannot be blank\\.$", "公告内容不能为空。", "通知メッセージを空にはできません。", "Le message de l’annonce ne peut pas être vide."),
            rule("^The notice message cannot exceed (\\d+) characters\\.$", "公告内容不能超过 $1 个字符。", "通知メッセージは $1文字を超えられません。", "Le message de l’annonce ne peut pas dépasser $1 caractères."),
            rule("^The prefix cannot exceed (\\d+) characters\\.$", "前缀不能超过 $1 个字符。", "prefix は $1文字を超えられません。", "Le préfixe ne peut pas dépasser $1 caractères."),
            rule("^messages cannot exceed (\\d+) entries\\.$", "messages 不能超过 $1 条。", "messages は $1件を超えられません。", "messages ne peut pas dépasser $1 entrées."),
            rule("^(MariaDB|PostgreSQL) notices cannot exceed (\\d+) entries\\.$", "$1 公告不能超过 $2 条。", "$1の通知は $2件を超えられません。", "Les annonces $1 ne peuvent pas dépasser $2 entrées."),
            rule("^(MariaDB|PostgreSQL) notice row is invalid\\. id=(\\d+)$", "$1 公告行无效。id=$2", "$1の通知行が無効です。id=$2", "La ligne d’annonce $1 est invalide. id=$2"),
            rule("^(MariaDB|PostgreSQL) settings row is invalid\\. id=(\\d+)$", "$1 设置行无效。id=$2", "$1の設定行が無効です。id=$2", "La ligne de paramètres $1 est invalide. id=$2"),
            rule("^(MariaDB|PostgreSQL) storage is not initialized\\.$", "$1 存储尚未初始化。", "$1ストレージは初期化されていません。", "Le stockage $1 n’est pas initialisé."),
            rule("^(MariaDB|PostgreSQL) JDBC driver was not found\\.$", "未找到 $1 JDBC 驱动。", "$1 JDBCドライバーが見つかりません。", "Le pilote JDBC $1 est introuvable."),
            rule("^messages\\[(\\d+)] must be a string\\.$", "messages[$1] 必须是字符串。", "messages[$1] は文字列である必要があります。", "messages[$1] doit être une chaîne."),
            rule("^(.+) must be a string\\.$", "$1 必须是字符串。", "$1 は文字列である必要があります。", "$1 doit être une chaîne."),
            rule("^(.+) must be an integer\\.$", "$1 必须是整数。", "$1 は整数である必要があります。", "$1 doit être un entier."),
            rule("^(.+) must be true or false\\.$", "$1 必须是 true 或 false。", "$1 は true または false である必要があります。", "$1 doit valoir true ou false."),
            rule("^(.+) must be between (\\d+) and (\\d+)\\.$", "$1 必须在 $2 到 $3 之间。", "$1 は $2〜$3 の範囲で指定してください。", "$1 doit être compris entre $2 et $3."),
            rule("^interval must be between 1 and (\\d+) seconds\\.$", "interval 必须在 1 到 $1 秒之间。", "interval は1〜$1秒で指定してください。", "interval doit être compris entre 1 et $1 secondes."),
            rule("^sync-interval-minutes must be between 0 and (\\d+) minutes\\.$", "sync-interval-minutes 必须在 0 到 $1 分钟之间。", "sync-interval-minutes は0〜$1分で指定してください。", "sync-interval-minutes doit être compris entre 0 et $1 minutes."),
            rule("^Number range: 1-(\\d+)$", "编号范围：1-$1", "番号範囲：1-$1", "Plage de numéros : 1-$1"),
            rule("^No notice exists at number (\\d+)\\.$", "编号 $1 的公告不存在。", "番号 $1 の通知はありません。", "Aucune annonce ne correspond au numéro $1."),
            rule("^language must be one of: (.+)\\.$", matcher -> localized(
                    "language 必须是以下值之一：" + matcher.group(1).replace(" or ", "、") + "。",
                    "language は " + matcher.group(1).replace(" or ", "、") + " のいずれかで指定してください。",
                    "language doit être l’une des valeurs suivantes : "
                            + frenchAlternatives(matcher.group(1)) + "."
            )),
            rule("^storage\\.mariadb\\.ssl-mode must be one of: disable, trust, verify-ca, verify-full\\.$", "storage.mariadb.ssl-mode 必须是 disable、trust、verify-ca、verify-full 之一。", "storage.mariadb.ssl-mode は disable、trust、verify-ca、verify-full のいずれかで指定してください。", "storage.mariadb.ssl-mode doit être disable, trust, verify-ca ou verify-full."),
            rule("^storage\\.postgresql\\.ssl-mode must be one of: disable, allow, prefer, require, verify-ca, verify-full\\.$", "storage.postgresql.ssl-mode 必须是 disable、allow、prefer、require、verify-ca、verify-full 之一。", "storage.postgresql.ssl-mode は disable、allow、prefer、require、verify-ca、verify-full のいずれかで指定してください。", "storage.postgresql.ssl-mode doit être disable, allow, prefer, require, verify-ca ou verify-full."),
            rule("^(.+) may contain only letters, numbers, and underscores\\.$", "$1 只能包含字母、数字和下划线。", "$1 には英字、数字、アンダースコアのみ使用できます。", "$1 ne peut contenir que des lettres, des chiffres et des traits de soulignement."),
            rule("^(.+) cannot be blank\\.$", "$1 不能为空。", "$1 を空にはできません。", "$1 ne peut pas être vide."),
            rule("^(.+) cannot exceed (\\d+) characters\\.$", "$1 不能超过 $2 个字符。", "$1 は $2文字を超えられません。", "$1 ne peut pas dépasser $2 caractères."),
            rule("^storage\\.mariadb\\.host contains unsupported characters\\.$", "storage.mariadb.host 包含不支持的字符。", "storage.mariadb.host に使用できない文字が含まれています。", "storage.mariadb.host contient des caractères non pris en charge."),
            rule("^storage\\.postgresql\\.host contains unsupported characters\\.$", "storage.postgresql.host 包含不支持的字符。", "storage.postgresql.host に使用できない文字が含まれています。", "storage.postgresql.host contient des caractères non pris en charge."),
            rule("^Unsupported storage\\.method value: (.+)$", "不支持的 storage.method 值：$1", "サポートされていない storage.method 値です：$1", "Valeur storage.method non prise en charge : $1"),
            rule("^Notice configuration loaded\\. storage=(.+)$", "Notice 配置已加载。storage=$1", "Notice の設定を読み込みました。storage=$1", "Configuration de Notice chargée. storage=$1")
    );

    private NoticeSecondaryLocalizer() {
    }

    static String translate(NoticeLanguage language, String english) {
        Localized exact = EXACT.get(english);
        if (exact != null) {
            return exact.select(language);
        }
        for (TranslationRule rule : RULES) {
            Matcher matcher = rule.pattern().matcher(english);
            if (matcher.matches()) {
                return rule.translation().apply(matcher).select(language);
            }
        }
        return FALLBACK.select(language);
    }

    private static Map.Entry<String, Localized> entry(String english, String zhCn, String ja, String fr) {
        return entry(english, localized(zhCn, ja, fr));
    }

    private static Map.Entry<String, Localized> entry(String english, Localized localized) {
        return Map.entry(english, localized);
    }

    private static TranslationRule nested(String regex, String zhPrefix, String jaPrefix, String frPrefix) {
        return rule(regex, matcher -> localized(
                zhPrefix + translate(NoticeLanguage.CHINESE_SIMPLIFIED, matcher.group(1)),
                jaPrefix + translate(NoticeLanguage.JAPANESE, matcher.group(1)),
                frPrefix + translate(NoticeLanguage.FRENCH, matcher.group(1))
        ));
    }

    private static TranslationRule rule(String regex, String zhCn, String ja, String fr) {
        return rule(regex, matcher -> localized(
                matcher.replaceFirst(zhCn),
                matcher.replaceFirst(ja),
                matcher.replaceFirst(fr)
        ));
    }

    private static TranslationRule rule(String regex, Function<Matcher, Localized> translation) {
        return new TranslationRule(Pattern.compile(regex), translation);
    }

    private static Localized localized(String zhCn, String ja, String fr) {
        return new Localized(zhCn, ja, fr);
    }

    private static String frenchAlternatives(String alternatives) {
        int lastSeparator = alternatives.lastIndexOf(" or ");
        if (lastSeparator < 0) {
            return alternatives;
        }
        return alternatives.substring(0, lastSeparator).replace(" or ", ", ")
                + " ou "
                + alternatives.substring(lastSeparator + 4);
    }

    private record Localized(String zhCn, String ja, String fr) {
        private String select(NoticeLanguage language) {
            return switch (language) {
                case CHINESE_SIMPLIFIED -> zhCn;
                case JAPANESE -> ja;
                case FRENCH -> fr;
                default -> throw new IllegalArgumentException("Unsupported secondary locale: " + language);
            };
        }
    }

    private record TranslationRule(Pattern pattern, Function<Matcher, Localized> translation) {
    }
}
