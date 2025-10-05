package com.example.demo.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.demo.model.IdType;
import com.example.demo.model.LastId;
import com.example.demo.repository.LastIdRepository;

import jakarta.transaction.Transactional;

@Component
public class IdGenerator {

	private int UNIQUE_CODE_LENGTH = 4;
	private int LAST_VALID_UNIQUE_CODE = 99999999;
	private int ADMIN_CODE = 10 * (int) Math.pow(10, UNIQUE_CODE_LENGTH);
	private int USER_CODE = 20 * (int) Math.pow(10, UNIQUE_CODE_LENGTH);
	private int POST_CODE = 30 * (int) Math.pow(10, UNIQUE_CODE_LENGTH);
	private int ANNOUNCEMENT_CODE = 40 * (int) Math.pow(10, UNIQUE_CODE_LENGTH);
	private int LIKE_CODE = 31 * (int) Math.pow(10, UNIQUE_CODE_LENGTH);
	private int COMMENT_CODE = 32 * (int) Math.pow(10, UNIQUE_CODE_LENGTH);

	@Autowired
	private LastIdRepository lastIdRepository;

	@Transactional
	public long generateId(IdType idType, Long parentId) {
		LastId lastId = lastIdRepository.findByIdType(idType).orElse(null);
		long lastUniqueCode;
		if (lastId == null) {
			lastUniqueCode = 0000;

		} else {
			lastUniqueCode = getUniqueCode(lastId.getLastId());

			if (lastId.getLastId() == LAST_VALID_UNIQUE_CODE) {
				System.err.println("Verilebilecek daha fazla ID kalmadı. ID -1 olarak döndürüldü.");
				return -1;
			}

			if (lastId.getLastId() == 0) {
				System.err.println("Bu tip için kaydedilen son ID -1. ID -1 olarak döndürüldü.");
				return -1;
			}

			if (idType.requiresParentId() && parentId == null) {
				System.err.println("parentId değeri gerekli. ID -1 olarak döndürüldü.");
				return -1;
			}
		}

		long newId;
		long parentIdUniqueCode;

		switch (idType) {
		case ADMIN:
			newId = ADMIN_CODE + lastUniqueCode + 1;
			break;
		case USER:
			newId = USER_CODE + lastUniqueCode + 1;
			break;
		case POST:
			parentIdUniqueCode = getUniqueCode(parentId);
			newId = (POST_CODE + parentIdUniqueCode) * (int) Math.pow(10, UNIQUE_CODE_LENGTH) + lastUniqueCode + 1;
			break;
		case ANNOUNCEMENT:
			parentIdUniqueCode = getUniqueCode(parentId);
			newId = (ANNOUNCEMENT_CODE + parentIdUniqueCode) * (int) Math.pow(10, UNIQUE_CODE_LENGTH) + lastUniqueCode
					+ 1;
			break;
		case LIKE:
			parentIdUniqueCode = getUniqueCode(parentId);
			newId = (LIKE_CODE + parentIdUniqueCode) * (int) Math.pow(10, UNIQUE_CODE_LENGTH) + lastUniqueCode + 1;
			break;
		case COMMENT:
			parentIdUniqueCode = getUniqueCode(parentId);
			newId = (COMMENT_CODE + parentIdUniqueCode) * (int) Math.pow(10, UNIQUE_CODE_LENGTH) + lastUniqueCode + 1;
			break;
		default:
			newId = -1;
			break;
		}

		if (newId == 0) {
			System.err.println("Yeni id oluşturulamadı ve ID -1 olarak döndürüldü.");
			return -1;
		}

		try {
			LastId newLastId = new LastId(idType, newId);
			lastIdRepository.save(newLastId);
			System.out.println("ID başarıyla oluşturuldu ve son ID olarak kaydedildi.");
			return newId;
		} catch (Exception e) {
			System.err.println("ID kaydedilirken bir sorun oluştu. ID -1 olarak döndürüldü.");
			return -1;
		}

	}

	public long getUniqueCode(long id) {
		return id % (int) Math.pow(10, UNIQUE_CODE_LENGTH);
	}

}
