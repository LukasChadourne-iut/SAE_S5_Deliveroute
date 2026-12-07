//Insertion données dans collection client : 
db.client.InsertOne({
    "prenom" : "John",
    "nom" : "Doe",
    "adresse" : {
        "rue" : "8 rue Allee de kerlann",
        "ville" : "Paris",
        "codePostal" : 56000,
        "latitude" : 47.66411,
        "longitude" : -2.783939
    }
})

db.client.InsertOne({
    "prenom" : "Jane",
    "nom" : "Doe",
    "adresse" : {
        "rue" : "32 Rue de Bahinos",
        "ville" : "Anglet",
        "codePostal" : 64600,
        "latitude" : 43.49484,
        "longitude" : -1.51788
    }
})

db.client.InsertOne({
    "prenom" : "Riley",
    "nom" : "Doe",
    "adresse" : {
        "rue" : "31 Bis Boulevard Voltaire",
        "ville" : "Marseille",
        "codePostal" : 13001,
        "latitude" : 43.302462,
        "longitude" : 5.383657
    }
})


//Insertion dans la collection modelePiece 

db.modelePiece.InsertOne({
   "reference" : "MPI001",
   "designation" : "Pièce#1",
   "poids (en kg)" : 8
})



db.modelePiece.InsertOne({
   "reference" : "MPI002",
   "designation" : "Pièce#2",
   "poids (en kg)" : 15
})

db.modelePiece.InsertOne({
   "reference" : "MPI003",
   "designation" : "Pièce#3",
   "poids (en kg)" : 3
})
 
//Insertion dans la collection commande: 
db.commande.InsertOne({
  "dateLivraison" :  " ",
   "status":"En attente de fabrication de toutes les pièces",
   "pieces":[
    {"designation" : "Pièce#3", "poids":3, "DateFabrication": "Date()", "etat" : "a livrer"},
    {"designation" : "Pièce#2", "poids":15, "DateFabrication": "", "etat" : "en cours de fabrication"}
  ],
  "client":{
      "prenom" : "Riley",
      "nom" : "Doe",
      "adresse" : {
        "latitude" : 43.302462,
        "longitude" : 5.383657
      }
   },
   "poidsTotal": 18
})



db.commande.InsertOne({
   "dateLivraison" : new Date("2026-12-14"),  
   "status":"Livrer colis",
   "pieces":[
    {"designation" : "Pièce#1", "poids":8, "DateFabrication": "Date()", "etat" : "a livrer"}
  ],
  "client":{
      "prenom" : "Jane",
      "nom" : "Doe",
      "adresse" : {
        "latitude" : 43.49484,
        "longitude" : -1.51788
      }
   },
   "poidsTotal": 8
})


db.commande.InsertOne({
   "dateLivraison" :  " ",
   "status":"En attente de fabrication de toute les pièces",
   "pieces":[
    {"designation" : "Pièce#3", "poids":3, "DateFabrication": "Date()", "etat" : "a livrer"},
    {"designation" : "Pièce#2", "poids":15, "DateFabrication": "", "etat" : "en cours de fabrication"},
    {"designation" : "Pièce#1", "poids":8, "DateFabrication": "Date()","etat":"a livrer"}
  ],
  "client":{
      "prenom" : "John",
      "nom" : "Doe",
      "adresse" : {
        "latitude" : 47.66411,
        "longitude" : -2.783939
      }
   },
   "poidsTotal": 26
})

db.comptes.InsertOne({
    "login": "adminDeliveroute",
    "pwd": "r00t",
    "role": "admin"
})

db.comptes.InsertOne({
    "login": "operateurDeliveroute",
    "pwd": "0p3r4t3ur",
    "role": "operateur"
})

db.comptes.InsertOne({
    "login": "livreurDeliveroute",
    "pwd": "l1vR3ur",
    "role": "livreur"
})
