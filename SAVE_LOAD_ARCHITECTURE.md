# Save / Load معماری نهایی پروژه

## ذخیره Player
هر Player در فایل جداگانه `Players/<username>.json` ذخیره می‌شود. این فایل شامل اطلاعات حساب، کیف پول، سختی بازی، گیاه‌ها و زامبی‌های بازشده، seed packetها، level گیاه‌ها و لیست بازی‌های نیمه‌تمام است.

مسیر ذخیره:
`Player -> PlayerSaveMapper.toDTO -> PlayerDTO -> UserLoader.savePlayerDTO -> JSON`

مسیر لود:
`JSON -> PlayerDTO -> PlayerSaveMapper.fromDTO -> Player`

## ذخیره بازی نیمه‌تمام
وقتی کاربر داخل Game Menu دستور `save game` یا `menu save` بدهد، یا با `exit` / `menu exit` از گیم منو خارج شود، بازی جاری در همان JSON پلیر ذخیره می‌شود. کلید هر سیو: `chapterName + chapterLevel` است. یعنی برای هر مرحله یک سیو فعال داریم و ذخیره جدید جایگزین قبلی همان مرحله می‌شود.

## شروع مرحله
وقتی کاربر طبق Game Menu فصل و مرحله را انتخاب می‌کند:
- `menu enter chapter -c <chaptername>`
- `enter level -l <level>`

ابتدا بازی جدید طبق AdventureManager ساخته می‌شود. سپس GameController بررسی می‌کند آیا برای همان chapter/level در JSON پلیر سیو وجود دارد یا نه:
- اگر وجود داشت: `PlayerSessionService.loadSavedGame` صدا زده می‌شود و بازی از DTO restore می‌شود.
- اگر وجود نداشت: همان بازی تازه ساخته‌شده ادامه پیدا می‌کند.

## برد / باخت
وقتی مرحله کامل شود (`cheat complete level` یا بعداً برد واقعی)، سیو همان مرحله حذف می‌شود چون طبق منطق بازی، مرحله تمام شده و نباید از وسط ادامه پیدا کند.
وقتی بازی باخت (`gameOver == true`)، سیو همان مرحله حذف می‌شود و دفعه بعد مرحله از اول ساخته می‌شود.

## تبدیل GameSaveDTO به object واقعی
`GameSaveService.restore` فقط orchestrator است و objectها را مستقیم نمی‌سازد. مسیر درست حفظ شده:

- TileDTO -> TileSaveLoader -> TileFactory -> Tile.restoreFromDTO
- PlantDTO -> PlantSaveLoader -> PlantFactory -> Plant.restoreFromDTO -> CurrentGameData.spawnPlant
- ZombieDTO -> ZombieSaveLoader -> ZombieFactory -> Zombie.restoreFromDTO -> CurrentGameData.spawnZombie
- SunDTO -> SunSaveLoader -> SunFactory -> Sun.restoreFromDTO
- ProjectileDTO -> ProjectileSaveLoader -> ProjectileFactory -> restoreFromDTO
- LawnMoverDTO -> LawnMoverSaveLoader -> LawnMoverFactory -> LawnMover.restoreFromDTO

## جلوگیری از ثبت تکراری
- `CurrentGameData.registerEntity` با `contains` جلوی ثبت تکراری را می‌گیرد.
- برای Plant/Zombie در زمان restore از `spawnPlant/spawnZombie` استفاده شده تا هم لیست مرکزی و هم tile هماهنگ شوند.
- Projectile و Sun در constructor خودشان register می‌شوند، اما SaveLoader دوباره register اطمینانی می‌زند؛ چون register idempotent است، duplicate ایجاد نمی‌شود.
- هنگام restore، lawn mowerهای default که در constructor CurrentGameData ساخته می‌شوند پاک می‌شوند و mowerهای فایل save جایگزین می‌شوند.

## Leaderboard
`LeaderBoardMenuService.getAllPlayers()` و `LeaderBoardMenuController.getAllPlayers()` اضافه شده‌اند و همه Playerهای ذخیره‌شده را از پوشه `Players` برمی‌گردانند.
