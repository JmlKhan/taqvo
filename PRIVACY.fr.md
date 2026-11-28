# Politique de confidentialité de Tazkir

_Dernière mise à jour le 28 novembre 2026. S’applique à Tazkir 1.0.0 et aux versions ultérieures sur Android et iOS._

Tazkir est une application islamique gratuite, sans compte, sans publicité et sans outil d’analyse. Elle
fonctionne hors ligne. Elle utilise Internet pour deux choses : envoyer des rapports de plantage
quand un problème survient, et télécharger les récitations du Coran lorsque vous le lui demandez.

## Ce qui reste sur votre téléphone

Tout ce que l’application sait est enregistré sur votre appareil et nulle part ailleurs :

- votre position, ou la ville que vous avez choisie, servant à calculer les horaires de prière et la qibla ;
- vos paramètres : calendrier de prière, choix de notification, voix de l’adhan, thème, récitateur ;
- vos signets du Coran et votre position de lecture ;
- vos compteurs de Tasbih ;
- les récitations que vous avez téléchargées.

Rien de tout cela ne nous est envoyé, ni à qui que ce soit. Il n’y a aucun serveur derrière Tazkir
et aucun compte à créer. Supprimer l’application supprime tout cela.

## Rapports de plantage

Cette section ne concerne que l’application iPhone. L’application Android n’envoie aucun rapport de plantage.

Tazkir utilise Firebase Crashlytics, un service de Google, pour trouver et corriger les
plantages. Quand l’application plante, un rapport est envoyé automatiquement à Google, en général
à la prochaine ouverture. Il contient l’erreur et l’endroit du code où elle s’est produite, la
version de l’application, le modèle et le système de votre téléphone, l’état du téléphone à ce
moment-là (mémoire et stockage libres, batterie, orientation de l’écran, etc.), l’heure et un
identifiant aléatoire de cette installation. Comme toute requête Internet, il montre aussi à
Google votre adresse IP. Il ne contient ni votre position, ni vos paramètres, signets ou
compteurs, et il n’y a ni compte ni nom auquel le rattacher.

Nous n’utilisons ces rapports que pour corriger l’application. Google les traite pour nous et les
conserve 90 jours. Le traitement des données par Firebase est décrit sur firebase.google.com/support/privacy.

L’application enregistre aussi sur votre téléphone un court rapport de son dernier plantage, que
vous pouvez nous envoyer par e-mail si vous le souhaitez.

## Position

L’application ne demande votre position que pour calculer les horaires de prière et la direction
de la qibla, et seulement si vous l’y autorisez. Choisir une ville dans la liste intégrée
fonctionne tout aussi bien et ne nécessite aucune autorisation. Votre position est utilisée sur
l’appareil et n’est jamais transmise.

## Téléchargement des récitations

Les récitations sont récupérées une sourate à la fois depuis le dépôt de données public de Tazkir
sur GitHub (github.com/MohamedAbulgasem/Taqwa-data), et uniquement lorsque vous touchez
Télécharger, que vous touchez Écouter sur une sourate que vous n’avez pas téléchargée, ou que
vous choisissez « Télécharger tout le Coran ». Par défaut, cela se fait via le Wi-Fi uniquement ;
vous pouvez autoriser les données mobiles dans Paramètres › Coran › Récitation.

Comme pour tout téléchargement, la requête montre à GitHub votre adresse IP et le fichier que
vous avez demandé, ce qui révèle le récitateur et la sourate. Elle ne comporte rien qui vous
identifie : aucun compte, aucun identifiant d’appareil, aucun cookie. La déclaration de
confidentialité de GitHub couvre ce que GitHub conserve de telles requêtes :
docs.github.com/site-policy/privacy-policies/github-general-privacy-statement.

Une fois que vous avez ouvert quoi que ce soit qui touche à la récitation, que ce soit la liste des récitateurs, les paramètres de Récitation ou un téléchargement, l’application vérifie aussi une fois par jour s’il existe une liste de récitateurs plus récente, depuis le même dépôt. Cette requête est la même pour tout le monde et ne révèle rien d’autre que votre adresse IP. Tant que vous n’avez pas utilisé la récitation une première fois, l’application ne fait aucune requête réseau pour la récitation.

Les récitations téléchargées peuvent être supprimées récitateur par récitateur dans Paramètres ›
Coran › Récitation › Téléchargements.

## Lecture à voix haute

Si vous choisissez de faire lire la traduction ou le tafsir à voix haute après chaque verset,
c’est une voix de synthèse vocale de votre téléphone qui s’en charge : l’une des voix d’Apple
sur iPhone ; sur Android, une voix du moteur de synthèse vocale du téléphone, une application
distincte (le plus souvent celle de Google ou de Samsung) qui a ses propres réglages et ses
propres conditions de confidentialité. Tazkir ne choisit que des voix qui fonctionnent hors ligne
et n’envoie elle-même le texte nulle part. Si un téléphone Android n’a pas la voix,
« Obtenir la voix » ouvre le téléchargement proposé par le moteur de synthèse vocale lui-même ;
sur iPhone, les voix s’ajoutent dans l’app Réglages.

## Sauvegardes

Tazkir n’utilise pas la sauvegarde d’applications d’Android : votre position et vos paramètres ne
sont donc pas copiés chez Google. Sur iOS, vos paramètres, vos signets, vos compteurs et vos
récitations téléchargées sont exclus de la sauvegarde iCloud ; les seules choses de Tazkir qui
soient sauvegardées sont les petits caches des widgets, les prochains horaires de prière et les
cent versets que le widget du verset du jour fait défiler, dont aucun ne contient votre position,
et cette sauvegarde est chiffrée par Apple et ne nous est jamais visible.

## Ce que Tazkir ne fait jamais

- Aucun compte, aucune connexion, aucun profil.
- Aucune publicité et aucun identifiant publicitaire.
- Aucun outil d’analyse ni statistique d’utilisation.
- Aucun SDK tiers qui communique avec Internet, hormis Firebase Crashlytics.
- Aucune vente de données, et aucun partage au-delà du traitement des rapports de plantage par Google pour notre compte.

Votre téléphone peut envoyer des rapports de plantage à Google ou à Apple selon ses propres
paramètres ; ceux-ci viennent du téléphone, et non de Tazkir, et ne contiennent rien qui vous
appartienne au-delà des détails techniques du plantage.

## Enfants

Les seules données que Tazkir collecte, quel que soit l’âge de la personne, sont les rapports de plantage décrits ci-dessus.

## Modifications

Si une future version a besoin du réseau pour quoi que ce soit de nouveau, cette page le dira
avant la sortie de cette version, et la date ci-dessus sera mise à jour.

## Contact

Écrivez à jmlkhon17@gmail.com.
